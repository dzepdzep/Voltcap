package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

/*
 * 922: several game windows ended in an empty half under their last line (Cinema, Magazine, Record crate, Arcade, Art library) although the
 * game has a story to tell. It stands in the room that is left there - never taking any from what was there before it.
 */

/** [top] as it is, then [rest] in exactly what [top] leaves of the height ([gap] between them); nothing left = no [rest]. */
@Composable
internal fun TopThenRest(modifier: Modifier = Modifier, gap: Dp = 8.dp, top: @Composable () -> Unit, rest: @Composable () -> Unit) {
    Layout({ Box { top() }; Box { rest() } }, modifier) { m, c ->
        val a = m[0].measure(c.copy(minHeight = 0))
        val left = if (c.hasBoundedHeight) c.maxHeight - a.height - gap.roundToPx() else 0
        val b = m[1].measure(c.copy(minWidth = 0, minHeight = 0, maxHeight = left.coerceAtLeast(0)))
        val used = a.height + if (b.height > 0) gap.roundToPx() + b.height else 0
        layout(maxOf(a.width, b.width, c.minWidth), used.coerceIn(c.minHeight, c.maxHeight)) {
            a.place(0, 0)
            if (b.height > 0) b.place(0, a.height + gap.roundToPx())
        }
    }
}

/** The game's story in the room it is given: as many whole lines as fit, none at all under [least] of them (one cut thought helps nobody). */
@Composable
internal fun RestStory(
    ctx: WinSceneCtx, ink: Color, size: TextUnit, line: TextUnit, modifier: Modifier = Modifier,
    family: FontFamily? = null, least: Int = 2, most: Int = 14, words: (String) -> String = { it }
) {
    val story = ctx.summary?.takeIf { it.isNotBlank() } ?: return
    BoxWithConstraints(modifier.semantics { this[QaClip.GivesWay] = true }) {
        val fits = restStoryLines(constraints.maxHeight, with(LocalDensity.current) { line.toPx() }, most)
        if (fits >= least) StoryPreview(words(story), fits, ink, family = family,
            style = androidx.compose.material3.LocalTextStyle.current.merge(TextStyle(fontSize = size, lineHeight = line, fontFamily = family)))
    }
}

/** How many whole lines of [line] px a room [room] px high has, [most] at the most. Pure. */
internal fun restStoryLines(room: Int, line: Float, most: Int): Int =
    if (line <= 0f) 0 else if (room == androidx.compose.ui.unit.Constraints.Infinity) most else ((room + 1) / line).toInt().coerceIn(0, most)
