package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.RaAchievementDetail

/**
 * 899 (owner, 30 Dec: "achievements in game window popups"): what every layout's achievements page shares for the controller. The page opens on
 * its first achievement; X shows all / the locked / the unlocked ones / what to go for next, from anywhere on it; Y opens the full list on the
 * achievement you are on. Which one that is - told by the rows, whatever a layout draws them like.
 */
internal object WinAchAt {
    /** The achievement the light is on (null: it is on none). */
    var lit: Int? = null
        private set
    /** The last one it was on in this window. */
    var last: Int? = null
    /** What the full list opens on: the game's key and the achievement. Taken once. */
    private var open: Pair<String, Int>? = null
    fun focus(id: Int, on: Boolean) { if (on) { lit = id; last = id } else if (lit == id) lit = null }
    fun openOn(game: String) { open = last?.let { game to it } }
    fun take(game: String): Int? = open?.takeIf { it.first == game }?.second.also { open = null }
}

private val WIN_ACH_SHOWS = setOf(Features.TrophyOrder.SET, Features.TrophyOrder.LOCKED, Features.TrophyOrder.UNLOCKED, Features.TrophyOrder.NEXT)

/** What X steps through for this set: what is shown; a set where that says nothing (all of them unlocked) steps its orders. Pure. */
internal fun winAchShows(all: List<RaAchievementDetail>): List<Features.TrophyOrder> =
    trophyOrders(all).let { o -> o.filter { it in WIN_ACH_SHOWS }.takeIf { it.size > 1 } ?: o }

/** The one after [now]; an order of its own counts as all of them. Pure. */
internal fun nextWinAchShow(all: List<RaAchievementDetail>, now: Features.TrophyOrder): Features.TrophyOrder =
    winAchShows(all).let { it[(it.indexOf(now).coerceAtLeast(0) + 1) % it.size] }

/** X's words: what the page shows now. Pure. */
internal fun winAchShowWord(all: List<RaAchievementDetail>, now: Features.TrophyOrder): String = when (now) {
    Features.TrophyOrder.LOCKED -> "Show: Locked"
    Features.TrophyOrder.UNLOCKED -> "Show: Unlocked"
    Features.TrophyOrder.NEXT -> "Show: Next up"
    else -> if (winAchShows(all).any { it == Features.TrophyOrder.LOCKED || it == Features.TrophyOrder.NEXT }) "Show: All" else "Order: " + now.afterOrder
}

/** 899: an opened achievement's words where a row said no more opened than closed (its text fits now): how many players have it, when you got it. */
internal fun achOpened(description: String, a: RaAchievementDetail, caps: Boolean = false) = androidx.compose.ui.text.buildAnnotatedString {
    append(description)
    val facts = listOfNotNull(a.unlockPercent?.let { "%.1f %% of players have it".format(it) },
        (a.dateEarnedHardcore ?: a.dateEarned)?.let { ("Earned " + earnedDay(it)).trim() }).joinToString("  ·  ")
    if (facts.isNotEmpty()) {
        append("\n"); pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold))
        append(if (caps) facts.uppercase() else facts); pop()
    }
}

/** The light onto the page's first achievement: from its order key, which stands before it in every layout; left on that key when there is none. */
internal suspend fun lightFirstAch(orderKey: FocusRequester, focus: FocusManager): Boolean {
    if (!focusWhenAttached(orderKey)) return false
    for (d in arrayOf(FocusDirection.Next, FocusDirection.Down)) {
        if (runCatching { focus.moveFocus(d) }.getOrNull() == true && WinAchAt.lit != null) return true
        runCatching { orderKey.requestFocus() }
    }
    return true
}

/** X beside the window's Back: it takes no width of its own (a window as narrow as its page would move aside for it) - it stands left of Back. */
@Composable
internal fun WinAchShowHint(word: String, onShow: () -> Unit) = Box(Modifier.layout { m, _ ->
    val p = m.measure(Constraints())
    layout(0, p.height) { p.place(-p.width, 0) }
}) { LabHint("X", word, onShow, Modifier.padding(end = 8.dp)) }
