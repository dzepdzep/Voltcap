package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics

/*
 * Update 830 (owner, 25 Dec: "I don't like stuff jumping around and in size"; update 460 said the same of the Cube): what stands on a
 * home stays where it is and as large as it is, whichever game you are on. A part one game has and the next hasn't (an achievement
 * bar, "Last played", a story, the second line of a long name) keeps its room; a word that changes ("Play" / "Continue") keeps the
 * room of the longest. FullText / StableFullText / FitText have `reserve` for the lines of a name. Checked by Steady830RoboTest.
 */

/** The room of what it is on, and nothing else: measured, never drawn, not read out, not tappable. */
internal fun Modifier.roomOnly(): Modifier = clearAndSetSemantics { }.layout { m, c ->
    val p = m.measure(c)
    layout(p.width, p.height) { }
}

/** [content] when [show]; else its room only - and not even that when [keep] is off (nothing in the library has this part). */
@Composable
internal fun SteadyPart(show: Boolean, keep: Boolean = true, content: @Composable () -> Unit) {
    if (show) content() else if (keep) Box(Modifier.roomOnly()) { content() }
}

/** The words a play button changes between. */
internal val PLAY_WORDS = listOf("Play", "Continue")

/** [content] with [word], as wide as with the longest of [words]: the button beside it never moves. */
@Composable
internal fun SteadyWord(word: String, words: List<String> = PLAY_WORDS, modifier: Modifier = Modifier, contentAlignment: Alignment = Alignment.Center, content: @Composable (String) -> Unit) {
    Box(modifier, contentAlignment = contentAlignment) {
        for (w in words) if (w != word) Box(Modifier.roomOnly()) { content(w) }
        content(word)
    }
}

/** 830: a fact of the game's window that is being looked up, or was and isn't known. */
internal const val WIN_NO_FACT = "—"

/** 830: for a line that stands anyway (the console's name): what isn't known is left out instead of a dash. */
internal fun String?.known(): String? = takeIf { it != WIN_NO_FACT }

/** 830: which parts of a game's window keep their room because they come in after it opened ([rememberWinHold]). */
internal data class WinHold(val details: Boolean, val trophies: Boolean)

/**
 * 830 (owner: "I don't like stuff jumping around and in size"): a game's window opened before the game's details were there was
 * small and grew when they came in - Play moved 30 to 60 dp under the thumb. A window that opens while they are being looked
 * up has their room from the start and keeps it until it closes, also when nothing is found. A game whose details are saved, and
 * one that nothing is looked up for, open as before.
 */
@Composable
internal fun rememberWinHold(g: com.shelf.launcher.data.Game, state: com.shelf.launcher.LauncherUiState): WinHold {
    val key = g.stableKey
    val held = androidx.compose.runtime.remember(key) { booleanArrayOf(false, false) }
    val bare = androidx.compose.runtime.remember(key) { state.metadata[key] == null }
    val noList = androidx.compose.runtime.remember(key) { state.raAchievementDetails[key].isNullOrEmpty() && (state.raProgress[key]?.NumPossibleAchievements ?: 0) == 0 }
    if (bare && (key in state.metadataLoading || state.metadataReady && !com.shelf.launcher.data.TitleMatch.skipScraping(g))) held[0] = true
    if (noList && key in state.raAchievementDetailsLoading) held[1] = true
    return WinHold(held[0], held[1])
}

/** The lines a held story keeps: what the usual story fills in a window. */
private const val HELD_STORY_LINES = 8

/** 830 (pure): the story of a window that keeps its room: the text, or what is known about it, with empty lines up to the usual length. */
internal fun heldStory(text: String?, loading: Boolean): String {
    val said = text ?: if (loading) "Looking up this game's story." else "No story for this game yet."
    return said + "\n\u00A0".repeat((HELD_STORY_LINES - (said.length + 44) / 45).coerceAtLeast(0))
}

/**
 * 830: in a window that opened while its game was looked up ([WinSceneCtx.held]): the part is as tall as it was while waiting ([atLeast]
 * at first), whatever comes in - more scrolls inside it. Elsewhere, nothing.
 */
@Composable
internal fun Modifier.keepRoom(ctx: WinSceneCtx, atLeast: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp.Hairline): Modifier {
    val kept = androidx.compose.runtime.remember(ctx.g.stableKey) { IntArray(1) }
    if (!ctx.held) return this
    val waiting = ctx.g.stableKey in ctx.state.metadataLoading
    return this.layout { m, c ->
        val p = if (waiting || kept[0] == 0) m.measure(c.copy(minHeight = atLeast.roundToPx().coerceIn(c.minHeight, c.maxHeight))).also { kept[0] = maxOf(kept[0], it.height) }
        else kept[0].coerceIn(c.minHeight, c.maxHeight).let { h -> m.measure(c.copy(minHeight = h, maxHeight = h)) }
        layout(p.width, p.height) { p.place(0, 0) }
    }
}
