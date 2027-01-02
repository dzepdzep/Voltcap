package com.shelf.launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A game's name that never gets cut off: it wraps onto up to two lines and, when that still isn't enough, the one you're
 * on ([scrolling]) slides along a single line so you can read all of it; the others take FullText's still form (810: never "…"). Always takes room for [lines] lines, so rows stay even.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ScrollingName(
    text: String, scrolling: Boolean, color: Color, fontSize: TextUnit, modifier: Modifier = Modifier,
    lineHeight: TextUnit = (fontSize.value * 1.2f).sp, fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null, style: TextStyle = TextStyle.Default, lines: Int = 2,
    /** 797 (D436): words stay whole - the size steps down for the longest word too (WholeWordsFitAutoSize). Off = as before. */
    wholeWords: Boolean = false
) {
    var overflows by remember(text, fontSize) { mutableStateOf(false) }
    // (Update 274, Toni: "a two-line name moves the row and brings it back" — the name was a Text the height of its two
    // lines, then, once it was found too long for them, a marquee box of [lines] × lineHeight: a different height for a
    // frame or two, so the row under / round it jumped and came back. Both now sit in the same fixed-height box.)
    val h = with(LocalDensity.current) { lineHeight.toDp() } * lines
    // (propagateMinConstraints: the name keeps the width the caller gives it — filled, or just its own — as before.)
    Box(modifier.height(h), contentAlignment = Alignment.TopStart, propagateMinConstraints = true) {
        // (v0.6.66, D125: on Lite too — there it slides a few times and stops, instead of never, so the name you're on is
        // always readable in full; the GT78 showed "Pokemon Silver Version (GB Compati…".)
        if (scrolling && overflows) {
            val lite = LocalLiteEffects.current
            Text(
                text, color = color, fontSize = fontSize, lineHeight = lineHeight, fontWeight = fontWeight, textAlign = textAlign, style = style,
                maxLines = 1, softWrap = false, overflow = TextOverflow.Clip,
                modifier = Modifier.fillMaxWidth().slideEnd().then(steadyRoom()).basicMarquee(iterations = if (lite) 3 else Int.MAX_VALUE, initialDelayMillis = 700, repeatDelayMillis = 900, velocity = 36.dp)
            )
        } else if (wholeWords) {
            // (800, D436: words whole - the size steps down to wholeWordsMin for the widest word and the lines; a word still wider
            // than the room at that size is drawn a little condensed (FitText's still treatment, never under STILL_CONDENSE_MIN)
            // instead of breaking inside itself. The one you're on slides whole when it still overflows, as before.)
            val words = remember(text) { nameWords(text) }
            val min = wholeWordsMin(fontSize)
            val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 8)
            val st = style.merge(TextStyle(fontSize = min, fontWeight = fontWeight, lineHeight = lineHeight))
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                val room = constraints.maxWidth
                // (inner width to lay the lines out at, and whether the widest word fits at all - 801)
                val plan = remember(words, room, st) {
                    if (room <= 0 || room == androidx.compose.ui.unit.Constraints.Infinity) room to true
                    else {
                        val wordW = words.maxOfOrNull { measurer.measure(it, st, softWrap = false, maxLines = 1).size.width } ?: 0
                        val k = stillCondense(room, wordW)
                        when {
                            k == null -> room to false
                            k < 1f -> kotlin.math.ceil(room / k).toInt() to true
                            else -> room to true
                        }
                    }
                }
                val inner = plan.first
                // (810, D469 - KONKR Hero x1.3 on 806: an unfocused name needing more lines than its row ended in "…" ('Super / Mario 3D…',
                // rule 11). Lines that don't hold it: FullText's still form over the same lines - condensed, else one line faded at its
                // end; the one you're on slides whole as before.)
                var cut by remember(text, fontSize, room) { mutableStateOf(false) }
                if (cut && !scrolling) {
                    FullText(text, color = color, fontSize = min, maxLines = lines, fontWeight = fontWeight, lineHeight = lineHeight,
                        textAlign = textAlign, style = style, wholeWords = true, still = true, reserve = false, modifier = Modifier.fillMaxWidth())
                } else if (!plan.second) {
                    // (801, D436 - the 800 fix condensed a word to at most 78 % and past that the line breaker split it - 'Earth / Bound'
                    // in a 36-40 dp column (HeroNameWholeWords436RoboTest). A word that wide even condensed: unfocused, the still line
                    // faded at its end (FullText's still form, 775a); the one you're on slides whole.)
                    if (scrolling) androidx.compose.runtime.LaunchedEffect(Unit) { overflows = true }
                    FullText(text, color = color, fontSize = min, maxLines = 1, fontWeight = fontWeight, lineHeight = lineHeight,
                        textAlign = textAlign, style = style, wholeWords = true, still = true, reserve = false, modifier = Modifier.fillMaxWidth())
                } else Text(
                    text, color = color, fontSize = fontSize,
                    autoSize = remember(words, fontSize, min) { WholeWordsFitAutoSize(fontSize.value, min.value, words) },
                    lineHeight = lineHeight, fontWeight = fontWeight, textAlign = textAlign, style = style,
                    maxLines = lines, minLines = lines, overflow = TextOverflow.Clip,
                    // (801, D436: a line break inside a word counts as not fitting - the one you're on slides whole)
                    onTextLayout = { overflows = it.hasVisualOverflow || brokenWord(it); if (it.hasVisualOverflow) cut = true },
                    modifier = if (inner > room) Modifier.fillMaxWidth().condensedTo(inner) else Modifier.fillMaxWidth()
                )
            }
        } else {
            // (810, D469: no "…" here either - the same still form as above when the lines don't hold the name)
            var cut by remember(text, fontSize) { mutableStateOf(false) }
            if (cut && !scrolling) FullText(text, color = color, fontSize = fitMin(fontSize), maxLines = lines, fontWeight = fontWeight,
                lineHeight = lineHeight, textAlign = textAlign, style = style, still = true, reserve = false, modifier = Modifier.fillMaxWidth())
            else Text(
                text, color = color, fontSize = fontSize,
                autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = com.shelf.launcher.ui.fitMin(fontSize), maxFontSize = fontSize), lineHeight = lineHeight, fontWeight = fontWeight, textAlign = textAlign, style = style,
                maxLines = lines, minLines = lines, overflow = TextOverflow.Clip,
                onTextLayout = { overflows = it.hasVisualOverflow; if (it.hasVisualOverflow) cut = true }
            )
        }
    }
}
