package com.shelf.launcher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.shelf.launcher.ui.theme.ShelfTheme

/**
 * Update 148: Settings search (and R1 › hold a tile) goes straight to the setting itself: its page and group open, then
 * the page scrolls to it and it lights up for a moment. It used to stop at the top of the page, a long scroll away.
 */
/** Update 490: how long a search jump waits for the page's groups to fold / open before it scrolls (their animations ~300 ms). */
internal const val JUMP_SETTLE_MS = 420L

/** 812 (D485): how often, and how far apart, a search jump asks for the focus until it is inside the result (~0.6 s in all). */
internal const val JUMP_FOCUS_TRIES = 5
internal const val JUMP_FOCUS_STEP_MS = 120L

internal object SettingsJump {
    /** The setting's name to scroll to (a search result's label); cleared once it's in view. */
    var pending by mutableStateOf<String?>(null)

    /**
     * Update 226 (#109): the control picked for [pending] when no control on the page has exactly that name. Many search
     * entries name the layout or explain the setting around the control's own title ("Card binder fan angle" for "Fan
     * angle", "Start in (startup category)"), so the jump opened the page and stopped at its top. Now the longest title of
     * a control on the page that stands in the search label as whole words (at least 4 letters) is lit instead.
     */
    var fallback by mutableStateOf<String?>(null)

    /** The controls on screen now, by their title in lower case (how many of each) — read only to pick [fallback]. */
    private val shown = HashMap<String, Int>()

    fun seen(label: String) { val k = label.lowercase(); shown[k] = (shown[k] ?: 0) + 1 }
    fun gone(label: String) { val k = label.lowercase(); val n = (shown[k] ?: 1) - 1; if (n <= 0) shown.remove(k) else shown[k] = n }

    /** The [fallback] for [want], or null when a control has exactly that name (or none fits). */
    fun bestFor(want: String): String? {
        val w = want.lowercase()
        if (shown.containsKey(w)) return null
        return shown.keys.asSequence()
            .filter { it.length >= 4 && wordsIn(w, it) }
            .sortedWith(compareByDescending<String> { it.length }.thenBy { it })
            .firstOrNull()
            // (841, D704: an entry no control on the page is named after lands on its group, never nowhere.)
            ?: SettingsIndex.all.firstOrNull { it.label.equals(want, ignoreCase = true) }?.foldTitle?.lowercase()?.takeIf { shown.containsKey(it) }
    }

    private fun wordsIn(text: String, part: String): Boolean {
        var from = 0
        while (true) {
            val at = text.indexOf(part, from)
            if (at < 0) return false
            val before = at == 0 || !text[at - 1].isLetterOrDigit()
            val end = at + part.length
            val after = end >= text.length || !text[end].isLetterOrDigit()
            if (before && after) return true
            from = at + 1
        }
    }
}

/**
 * The place for setting [label] (its title as the search lists it): scrolled into view and lit when a search picks it.
 * Put on the control's outermost layout (SwitchRow, RowChoice, sliders, groups do this themselves).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun jumpAnchor(label: String, onHit: (() -> Unit)? = null): Modifier {
    val pending = SettingsJump.pending
    androidx.compose.runtime.DisposableEffect(label) {
        SettingsJump.seen(label)
        onDispose { SettingsJump.gone(label) }
    }
    // (Update 226, #109: no control named exactly as the search entry — once the page and its groups are open, the one
    // whose title the entry contains is lit instead; every anchor works out the same pick, the picked one claims it.)
    LaunchedEffect(pending) {
        val want = pending ?: run { if (SettingsJump.fallback != null) SettingsJump.fallback = null; return@LaunchedEffect }
        kotlinx.coroutines.delay(550)
        if (SettingsJump.pending == want && SettingsJump.fallback == null && SettingsJump.bestFor(want).equals(label, ignoreCase = true)) {
            SettingsJump.fallback = label
        }
    }
    val hit = pending != null && (pending.equals(label, ignoreCase = true) || SettingsJump.fallback.equals(label, ignoreCase = true))
    val req = remember { BringIntoViewRequester() }
    val flash = remember { Animatable(0f) }
    val accent = ShelfTheme.accent
    val folds = LocalFoldKeys.current
    val flashScope = androidx.compose.runtime.rememberCoroutineScope()
    val focusReq = remember { androidx.compose.ui.focus.FocusRequester() }
    val inside = remember { androidx.compose.runtime.mutableStateOf(false) }
    // (815, D485: a heading has nothing to focus inside it - for a moment it is a focus stop of its own, the jump lands on it and goes
    // on DOWN to the first control under it)
    val stop = remember { androidx.compose.runtime.mutableStateOf(false) }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    LaunchedEffect(hit) {
        if (hit) {
            // Its groups stay open once the jump is over (and a group that is itself the result opens too).
            folds.forEach { openFold(it) }
            onHit?.invoke()
            // (Update 490, search follow-up — owner, KONKR: "Battery watcher opened the page without locating the group".
            // The page was scrolled while every group stood open for the search, then clearing the jump folded the other
            // groups and the page closed up under it, so the result ended somewhere else. Now the jump is claimed first,
            // the other groups fold, and the scroll and the D-pad focus come after the page has settled — in this scope,
            // because claiming the jump ends this effect.)
            if (SettingsJump.pending.equals(label, ignoreCase = true) || SettingsJump.fallback.equals(label, ignoreCase = true)) {
                SettingsJump.pending = null
                SettingsJump.fallback = null
            }
            flashScope.launch {
                kotlinx.coroutines.delay(JUMP_SETTLE_MS)
                runCatching { req.bringIntoView() }
                // The controller lands on the result itself (its first control), not on the search box.
                // (812, D485 - KONKR on 810: one request, and the page's own back row / the closing search took the focus after it -
                // the D-pad sat on the off-screen back arrow, the setting 6+ presses away. It asks again until the focus really is
                // inside the result (jumpFocusTries), then brings it into view.)
                // (842: a heading has nothing to focus, so asking five times only kept you waiting - twice nothing there is enough.)
                var none = 0
                for (t in 1..JUMP_FOCUS_TRIES) {
                    if (!inside.value && !runCatching { focusReq.requestFocus(androidx.compose.ui.focus.FocusDirection.Enter) }.getOrDefault(false)) none++
                    if (none >= 2) break
                    kotlinx.coroutines.delay(JUMP_FOCUS_STEP_MS)
                }
                // (815, D485 - KONKR on 812, 'Alignment': the found place was the section's heading (a text), the request found nothing
                // to focus and the D-pad stayed on the back arrow. Nothing inside: the heading takes the focus itself and hands it DOWN.)
                if (!inside.value) {
                    stop.value = true
                    kotlinx.coroutines.delay(JUMP_FOCUS_STEP_MS)
                    runCatching { focusReq.requestFocus() }
                    kotlinx.coroutines.delay(JUMP_FOCUS_STEP_MS)
                    if (inside.value) runCatching { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
                    stop.value = false
                }
                kotlinx.coroutines.delay((JUMP_SETTLE_MS - JUMP_FOCUS_TRIES * JUMP_FOCUS_STEP_MS).coerceAtLeast(0L))
                runCatching { req.bringIntoView() }
                flash.snapTo(1f)
                flash.animateTo(0f, tween(1800))
            }
        }
    }
    return Modifier
        .bringIntoViewRequester(req)
        .onFocusChanged { inside.value = it.hasFocus }
        .focusRequester(focusReq)
        // (815: a focus stop only for the moment a jump lands on a heading - otherwise no focus target here at all, so the D-pad's
        // search never meets it; a switched-off stop still caught DOWN in the real Settings window and lost the focus)
        .then(if (stop.value) Modifier.focusable() else Modifier)
        .drawBehind {
            val a = flash.value
            if (a > 0f) drawRoundRect(accent.copy(alpha = 0.28f * a), cornerRadius = CornerRadius(12.dp.toPx()))
        }
}
