package com.shelf.launcher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.AchievementSeen
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.RA_DISPLAY_ORDER
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.RaBadges
import com.shelf.launcher.ui.theme.Ds
import kotlinx.coroutines.delay

/**
 * 831 (owner: "we said to improve those animations"): new unlocks played only in the full achievements list - a layout's game window has
 * its own achievements page, and there they never showed (and stayed marked NEW on the cover for good). Opening that page now plays
 * the same stage ([NewUnlockStage], the reveal chosen in Settings) over the window, once, then goes by itself; any button or a tap
 * skips it. Nothing of the page moves and the D-pad's place in it stays: the stage takes no focus, the window hands it the keys.
 */
internal object UnlockMoment {
    /** Ends the moment on screen, null when none is. */
    internal var skip: (() -> Unit)? = null
    /** The button that skipped it: its release belongs to it too (B's would close the page). */
    private var held: Long? = null

    /** The window's keys come here first: true when the moment used it. */
    fun key(e: KeyEvent): Boolean {
        val code = e.key.keyCode
        if (e.type == KeyEventType.KeyUp && held == code) { held = null; return true }
        val end = skip
        if (end == null) {
            if (e.type != KeyEventType.KeyDown) return false
            // (Still held down: its repeats are the skip's too. A new press is the page's.)
            if (held == code && e.nativeKeyEvent.repeatCount > 0) return true
            held = null
            return false
        }
        // (A release of the press that opened the page is not a skip; it is nobody's.)
        if (e.type != KeyEventType.KeyDown) return false
        held = code
        end()
        return true
    }
}

/** At most this many badges play; the line under them counts all. */
internal const val MOMENT_BADGES = 12

/** The badges a moment plays, in the set's order: the new ones that are really unlocked. Pure. */
internal fun momentBadges(list: List<RaAchievementDetail>, pending: Set<Int>): List<RaAchievementDetail> =
    if (pending.isEmpty()) emptyList() else list.filter { it.id in pending && it.isUnlocked }.sortedWith(RA_DISPLAY_ORDER)

/** Over a game window: the new unlocks of [g] when its achievements page ([onPage]) opens. */
@Composable
internal fun WindowUnlockMoment(g: Game, list: List<RaAchievementDetail>, onPage: Boolean) {
    val key = AchievementSeen.keyFor(g) ?: return
    val context = LocalContext.current
    // What the page shows as new is looked at once it closes.
    if (onPage && list.isNotEmpty()) DisposableEffect(key) { onDispose { AchievementSeen.markViewed(context, key) } }
    var playing by remember(key) { mutableStateOf<List<RaAchievementDetail>>(emptyList()) }
    var celebrate by remember(key) { mutableStateOf(false) }
    LaunchedEffect(key, onPage, list) {
        if (!onPage || list.isEmpty() || playing.isNotEmpty()) return@LaunchedEffect
        val rec = AchievementSeen.get(context, key) ?: return@LaunchedEffect
        val new = momentBadges(list, rec.pending)
        if (new.isEmpty()) return@LaunchedEffect
        if (Features.unlockAnimation.value) playing = new
        else {
            AchievementSeen.markAnimated(context, key, new.map { it.id })
            celebrate = Features.completionCelebration.value && AchievementSeen.takeCompletion(context, key)
        }
    }
    if (playing.isNotEmpty() && onPage) {
        val shown = remember { Animatable(0f) }
        var leaving by remember { mutableStateOf(false) }
        val end = {
            if (!leaving) {
                leaving = true
                AchievementSeen.markAnimated(context, key, playing.map { it.id })
            }
        }
        DisposableEffect(Unit) { UnlockMoment.skip = end; onDispose { if (UnlockMoment.skip === end) UnlockMoment.skip = null } }
        var played by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { shown.animateTo(1f, tween(180)) }
        LaunchedEffect(played) { if (played) { delay(1500); end() } }
        LaunchedEffect(leaving) {
            if (leaving) {
                shown.animateTo(0f, tween(180))
                celebrate = Features.completionCelebration.value && AchievementSeen.takeCompletion(context, key)
                playing = emptyList()
            }
        }
        Box(
            Modifier.fillMaxSize().graphicsLayer { alpha = shown.value }.background(Color.Black.copy(alpha = 0.72f))
                .pointerInput(Unit) { detectTapGestures { end() } }
                .semantics { contentDescription = if (playing.size == 1) "New unlock" else "New unlocks" },
            contentAlignment = Alignment.Center
        ) {
            NewUnlockStage(
                playing.take(MOMENT_BADGES).map { StageBadge(it.id, RaBadges.url(it.badgeName), it.title ?: "Achievement", it.points) },
                unlocked = list.count { it.isUnlocked }, total = list.size, count = playing.size,
                modifier = Modifier.padding(16.dp).widthIn(max = 560.dp).clip(RoundedCornerShape(Ds.rLarge)).background(Color(0xFF15161C)).verticalScroll(rememberScrollState()),
                onPlayed = { played = true }
            )
        }
    }
    if (celebrate) CompletionCelebration(
        images = list.sortedWith(RA_DISPLAY_ORDER).map { RaBadges.url(it.badgeName) }, title = gameDisplayName(g.name), total = list.size
    ) { celebrate = false }
}
