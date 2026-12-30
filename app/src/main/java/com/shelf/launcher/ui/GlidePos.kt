package com.shelf.launcher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.shelf.launcher.data.Features
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Update 826 (D558): the spring for a place counted in games, pages or steps. Compose's own spring calls 0.01 "there" and sets the
 * rest at once: fine for pixels, but 0.01 of a game / page is 2-6 px - so every such glide slowed down and then hopped its last
 * pixels (Case stacks, Console stack, Night menu, Panels, Orbit, Coverflow, Bubbles' pages ...). Here "there" is a fraction of a pixel.
 */
internal fun glideSpring(dampingRatio: Float, stiffness: Float): androidx.compose.animation.core.SpringSpec<Float> =
    if (StepPace.held()) androidx.compose.animation.core.spring(Spring.DampingRatioNoBouncy, maxOf(stiffness, HELD_PULL), GLIDE_THERE)
    else androidx.compose.animation.core.spring(dampingRatio, stiffness, GLIDE_THERE)
/** 851 (D741): what every such glide pulls with at the least while a button is held: 20 games a second leave it about a game behind, not three to five. */
internal const val HELD_PULL = 2400f
/** 863: the same for the rows whose picked game stands at the left edge (Tile home's Big cover, Spotlight, Arctic): a game behind is a game off the screen there. */
internal const val HELD_EDGE = 10000f
internal const val GLIDE_THERE = 0.0005f

/**
 * Update 374: the place of a scrolling row / list in games, glided from game to game at the Moving between games speed
 * (the logic Case stacks' stage uses, shared by Coverflow details' shelf and Artwork library's list). A held D-pad carries
 * the glide's speed on instead of restarting; a new category or a re-sort jumps; a far jump glides only its last two steps.
 * [vFocus] is the virtual place ([rememberLoopFocus]), [keys] the games' keys ([gameKeys]).
 */
@Composable
internal fun rememberGlidePos(vFocus: Int, count: Int, keys: List<String>, loop: Boolean): Animatable<Float, androidx.compose.animation.core.AnimationVector1D> {
    val pos = remember(CategorySlide.changes) { Animatable(vFocus.toFloat()) } // (871, D823)
    val animate = rememberAnimationsEnabled()
    val glide = Features.rowGlide.state.value
    val scope = rememberCoroutineScope()
    val firstKey = keys.firstOrNull()
    val shownList = remember { arrayOfNulls<Any>(2) }
    val lastTo = remember { intArrayOf(vFocus) }
    val lastGame = remember { arrayOfNulls<String>(1) }
    LaunchedEffect(vFocus, count, firstKey) {
        val target = vFocus.toFloat()
        val newList = shownList[0] != firstKey || shownList[1] != count
        shownList[0] = firstKey
        shownList[1] = count
        val from = lastTo[0]
        lastTo[0] = vFocus
        val gameKey = if (count > 0) keys.getOrNull(if (loop) vFocus.mod(count) else vFocus) else null
        val same = gameKey != null && gameKey == lastGame[0]
        lastGame[0] = gameKey
        if (!animate || newList) pos.snapTo(target)
        else {
            // The same game at a new place (re-sorted, art came in): stay where it is.
            if (vFocus != from && same) pos.snapTo(pos.value + (vFocus - from))
            else if (abs(vFocus - from) > 12) pos.snapTo(target + if (vFocus > from) -2f else 2f)
            if (pos.value != target || pos.targetValue != target) scope.launch {
                pos.animateTo(target, glideSpring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = glide.stiffness))
            }
        }
    }
    return pos
}

/**
 * 851 (D741, Flip 2: Right held down, the covers were missing on the left / the row stood empty): how fast you go through the games.
 * [mark] is called for every step, whichever way a layout takes it (852, D748: about twenty homes step through their own keys and never
 * said so; a step told twice counts once); a held D-pad repeats about every 50 ms, a quick hand taps no faster than every 150.
 */
internal object StepPace {
    private const val QUICK = 130L
    private const val SAME = 12L
    /** Once running, a slow frame or two (the steps of a frame come all at once, the next ones a long frame later) doesn't end it. */
    private const val STAY = 180L
    /** A held button repeats about every 50 ms; none for this long and its letting go was missed (another window took it). */
    private const val LOST = 700L
    @Volatile private var last = Long.MIN_VALUE / 2
    @Volatile private var running = false
    fun mark(now: Long = android.os.SystemClock.uptimeMillis()) { if (now - last in 0..SAME) return; running = now - last in 0..(if (running) STAY else QUICK); last = now }
    @Volatile private var keyAt = Long.MIN_VALUE / 2
    /**
     * 867 (D760, D761, Flip 2: with Right held the pages still slid and the picked game was off the screen): told by the button itself. The
     * pace alone was wrong on exactly the frames that take long - its steps bunch up there, and a held button passed for single presses.
     */
    fun key(down: Boolean, repeat: Int, now: Long = android.os.SystemClock.uptimeMillis()) { keyAt = if (down && repeat > 0) now else Long.MIN_VALUE / 2 }

    /** The games run past (a button held): names and facts are simply there - faded in from nothing 20 times a second they were never seen. */
    fun held(now: Long = android.os.SystemClock.uptimeMillis()): Boolean = now - keyAt in 0..LOST || (running && now - last in 0..STAY)
}

/**
 * 863 (D760, Flip 2, Left held in Tile home's Big cover and Spotlight: the row stood still for 0.4 s while the names ran on): [animateTo]
 * for a glide started from a LaunchedEffect. Each step ends the effect, and with it the glide: its speed was gone and the next one
 * didn't move in its first frame - with a step in every frame the row never moved at all. The glide outlives its effect here, so the next one
 * takes it over as it is (Animatable's own hand-over: same clock, same speed); a snap or a new target still stops it.
 */
internal suspend fun Animatable<Float, androidx.compose.animation.core.AnimationVector1D>.glideOn(target: Float, spec: androidx.compose.animation.core.AnimationSpec<Float>) {
    kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) { animateTo(target, spec) }
}

/**
 * 867 (D760): the place a row whose picked game stands at the edge is drawn at while a button is held: never further than this from the game
 * picked. The frame that brings the new name comes before the glide's first own frame - the row stood a whole game behind there, on every step.
 * [held]: whether the step to [target] was a held one (kept for that step, so nothing hops when the button is let go).
 */
internal fun heldNear(at: Float, target: Float, held: Boolean): Float = if (held) at.coerceIn(target - HELD_NEAR, target + HELD_NEAR) else at
internal const val HELD_NEAR = 0.25f

/**
 * 871 (D760, D761, pure): the first place in view of a row that moves only when the game picked would leave it. With a button [held] one more
 * place is kept beside that game: the row is drawn up to a quarter behind ([heldNear]), and at the very edge that quarter was cut off.
 */
internal fun firstInView(first: Int, at: Int, perView: Int, held: Boolean, last: Int = Int.MAX_VALUE, least: Int = 0): Int {
    val beside = if (held && perView >= 3) 1 else 0
    val f = if (at - beside < first) at - beside else if (at + beside > first + perView - 1) at + beside - perView + 1 else first
    return f.coerceIn(least, maxOf(least, last))
}
/** 871: [heldNear] for a row of [perView] places ([firstInView]): with no room to spare it stands right at the game picked. */
internal fun heldView(at: Float, first: Int, perView: Int, held: Boolean): Float = if (held && perView < 3) first.toFloat() else heldNear(at, first.toFloat(), held)

/** 863: [spec], or with a button held the quick one of the rows whose picked game stands at the left edge. */
internal fun edgeSpring(spec: androidx.compose.animation.core.AnimationSpec<Float>): androidx.compose.animation.core.AnimationSpec<Float> =
    if (StepPace.held()) androidx.compose.animation.core.spring(Spring.DampingRatioNoBouncy, HELD_EDGE, GLIDE_THERE) else spec

/**
 * 851 (D741): the spring for a place that moves a step at a time, as quick as a tween of [ms]. A tween starts from a standstill at every
 * new step, so with the button held the row hardly moved and its games were gone; a spring carries its speed on. While the button is held it pulls
 * harder, so the game picked stays in view.
 */
internal fun stepSpring(ms: Int): androidx.compose.animation.core.SpringSpec<Float> = glideSpring(Spring.DampingRatioNoBouncy, stepStiffness(ms))
internal fun stepStiffness(ms: Int): Float {
    val k = 6200f / ms.coerceAtLeast(60)
    return if (StepPace.held()) maxOf(k * k, HELD_PULL) else k * k
}

/**
 * 851 (D741): the places a row has to make covers around: [target], and back to where it still is ([now], read without following it) - a held
 * button leaves the row two or three games behind, and it stood empty there. Further back than [most] it is a jump: the target alone.
 */
internal fun trailing(target: Int, most: Int = TRAIL, now: () -> Float): IntRange {
    val p = androidx.compose.runtime.snapshots.Snapshot.withoutReadObservation { now() }
    if (abs(p - target) > most) return target..target
    return minOf(target, kotlin.math.floor(p).toInt())..maxOf(target, kotlin.math.ceil(p).toInt())
}
internal const val TRAIL = 8

/** 851 (D741): a lazy row on to [target]: Compose's own glide, or while a button is held a quicker one (its own fell behind until the game picked was out of view). */
internal suspend fun androidx.compose.foundation.lazy.LazyListState.glideToItem(target: Int) {
    val info = layoutInfo; val a = info.visibleItemsInfo.firstOrNull()
    if (StepPace.held() && a != null) {
        val by = (target - a.index) * (a.size + info.mainAxisItemSpacing).toFloat() - (firstVisibleItemScrollOffset + (firstVisibleItemIndex - a.index) * (a.size + info.mainAxisItemSpacing))
        animateScrollBy(by, androidx.compose.animation.core.spring(Spring.DampingRatioNoBouncy, HELD_PULL))
    }
    animateScrollToItem(target)
}

/**
 * 896 (D915): a list that follows the game picked, with a button held: every step started its glide afresh from a standstill, so the picture stood
 * still and the game picked ran out of view. A held step stands at its new place in the frame that shows it ([place]); [HeldStep.took] says so
 * to the glide of that step, which then leaves it alone. Let go, nothing moves: the list is there already.
 */
@androidx.compose.runtime.Composable
internal fun rememberHeldStep(step: Int, place: () -> Unit): HeldStep {
    val h = androidx.compose.runtime.remember { HeldStep(step) }
    if (h.step != step) androidx.compose.runtime.SideEffect {
        h.step = step; h.held = StepPace.held()
        if (h.held) place()
    }
    return h
}
internal class HeldStep(var step: Int) { var held = false; fun took(s: Int): Boolean = held && step == s }
