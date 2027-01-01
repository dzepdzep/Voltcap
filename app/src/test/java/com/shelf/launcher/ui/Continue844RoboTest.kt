package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.data.BackgroundStyle
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import com.shelf.launcher.ui.theme.contrastRatio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 844: the lower screen goes on where the main one ends (D635). Its ground is the home's own scene, still, and its words read on it in every
 * layout and on every kind of background; what it says is what the main screen doesn't. CLOUD (Robolectric), not a second screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class Continue844RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val games = (1..4).map { Game("Game %02d".format(it), "SNES", 1, SourceType.ROM, romPath = "/r/$it.sfc") }
    private var layout by mutableStateOf(HomeLayout.CLASSIC)
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue; compose.mainClock.autoAdvance = false }
    @org.junit.After fun putBack() { HomeGround.tell(BackgroundStyle.ART, null, null, null) }

    /** Words, small words and the accent against what is really drawn there, all over the ground (its worst 3 % left out: a star, a line). */
    @Test fun wordsReadOnEveryGround() {
        var look: LowerLook? = null; var host: android.view.View? = null
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = AppTheme.EMBER) {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) { Box(Modifier.size(553.dp, 482.dp)) { key(layout) {
                val l = lowerLookFor(layout, false); look = l
                val st = LauncherUiState(games = games, appearance = AppearanceSettings(homeLayout = layout))
                LowerGround(StyleCtx(st, games, 0, emptyMap(), emptyList(), StyleActions({}, {}, {}, {}, {}, {}, {}, {}, {}), st.appearance.cardArtFor(layout), true, emptyList(), 0, "All"), layout, l)
            } } }
        } }
        val bad = ArrayList<String>(); val seen = HashMap<HomeLayout, Color>()
        for (style in listOf(BackgroundStyle.ART, BackgroundStyle.BLACK)) for (l in HomeLayout.entries.filter { it.lowerKind != null }) {
            HomeGround.tell(style, null, null, null); layout = l; frames(26)
            val b = hardwareShot(host!!); val k = look!!
            val px = ArrayList<Color>(); for (y in 4 until 480 step 7) for (x in 4 until 550 step 7) px += Color(b.getPixel(x, y))
            fun worst(c: Color) = px.map { contrastRatio(c.compositeOver(it), it) }.sorted()[px.size * 3 / 100]
            worst(k.ink).let { if (it < 4.5f) bad += "$l on $style: words ${"%.2f".format(it)}" }
            worst(k.muted).let { if (it < 3f) bad += "$l on $style: small words ${"%.2f".format(it)}" }
            worst(k.accent).let { if (it < 2.4f) bad += "$l on $style: accent ${"%.2f".format(it)}" }
            if (k.pale != (px.map { it.luminance() }.average() > 0.5)) bad += "$l on $style: pale is ${k.pale}"
            seen[l] = Color(px.map { it.red }.average().toFloat(), px.map { it.green }.average().toFloat(), px.map { it.blue }.average().toFloat())
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
        // it is the layout's own room: green stays green, blue blue, violet violet, paper pale
        fun c(l: HomeLayout) = seen.getValue(l)
        for (l in listOf(HomeLayout.PANELS, HomeLayout.GREENCORE, HomeLayout.CAMERA)) assertTrue("$l is green: ${c(l)}", c(l).green > c(l).red && c(l).green > c(l).blue)
        for (l in listOf(HomeLayout.BUBBLES, HomeLayout.STORAGE, HomeLayout.FILESELECT, HomeLayout.CUBE)) assertTrue("$l is blue: ${c(l)}", c(l).blue > c(l).red)
        assertTrue("the sky stays pale", c(HomeLayout.AIRY).luminance() > 0.6f)
    }

    /** What it says about a game is what the main screen leaves out; the pictures are the ones it isn't showing. */
    @Test fun itSaysWhatTheMainScreenDoesNot() {
        val meta = GameMetadata("T", "A story.", 2001, 91, 3, listOf("RPG"), "Dev", 10.0, 20.0, 40.0, metacritic = 80, publisher = "Pub")
        val h = 3_600_000L
        assertEquals(listOf("Main story" to "About 15 h to go", "Everything" to "About 40 h", "Critics" to "91 of 100", "Made by" to "Dev"), lowerMoreLines(meta, 5 * h).map { it.first to it.second })
        assertEquals("About 20 h", lowerMoreLines(meta, 0L)[0].second); assertEquals("Past its 20 h", lowerMoreLines(meta, 25 * h)[0].second); assertEquals(1f, lowerMoreLines(meta, 25 * h)[0].third!!, 0f)
        assertTrue(lowerMoreLines(null, 9 * h).isEmpty())
        // not the cover, not what stands behind the home, nothing twice
        assertEquals(listOf("Screenshot" to "s2", "Wide art" to "w", "Logo" to "l"), lowerPictures(listOf("s1", "s2"), "w", "s1", "l", "c", "s1"))
        assertEquals("only the backdrop is there: better than none", listOf("Backdrop" to "h", "Logo" to "l"), lowerPictures(emptyList(), "c", "h", "l", "c", "h"))
        assertTrue(lowerPictures(emptyList(), null, null, null, "c", null).isEmpty())
    }

    /** 848: the covers under the lit letter: from its first game on by name, whatever the list's order; the one you're on is among them, the row is full. */
    @Test fun whatStandsUnderALetter() {
        val names = listOf("Zelda", "Golden Sun", "Advance Wars", "1942", "Gradius", "Gex", "Metroid")
        assertEquals(listOf("Gex", "Golden Sun", "Gradius"), lowerUnderLetter(names, 1, 3).map { names[it] })
        assertEquals("further on for a later one", listOf("Golden Sun", "Gradius"), lowerUnderLetter(names, 4, 2).map { names[it] })
        assertEquals("full at the end too", listOf("Gradius", "Metroid", "Zelda"), lowerUnderLetter(names, 0, 3).map { names[it] })
        assertEquals("1942", names[lowerUnderLetter(names, 3, 2).first()]); assertEquals(7, lowerUnderLetter(names, 0, 9).size)
        assertTrue(lowerUnderLetter(emptyList(), 0, 3).isEmpty())
    }

    /** 850: the page of the same console's games: it keeps its games and their order while you go through it. */
    @Test fun gamesOfTheSameConsoleStandStill() {
        val p = listOf("SNES", "GBA", "GBA", "SNES", "GBA", "GBA", "N64")
        assertEquals(true to listOf(1, 2, 4), lowerAlike(p, 1, 3)); assertEquals(lowerAlike(p, 1, 3), lowerAlike(p, 4, 3))
        assertEquals(true to listOf(5), lowerAlike(p, 5, 3))
        assertEquals("the only one of its console: everything here", false to listOf(6), lowerAlike(p, 6, 3)); assertEquals(false to p.indices.toList(), lowerAlike(p, 6, 9))
        assertTrue(lowerAlike(listOf("GBA"), 0, 3).second.isEmpty()); assertTrue(lowerAlike(emptyList(), 0, 3).second.isEmpty())
    }

    /** 849: one, two or three rows of covers, always inside the room, three beside each other at least. */
    @Test fun theCoversFillTheRoomUnderAList() {
        for (w in listOf(180f, 240f, 300f, 520f)) for (h in 60..420 step 7) {
            val (n, high, rows) = lowerRestGrid(w, h.toFloat())
            assertTrue("$w x $h: $n x $rows of $high", n >= 3 && rows in 1..3 && rows * high + (rows - 1) * 6f <= h + 0.1f && n * high * 0.72f + (n - 1) * 6f <= w + 0.1f)
        }
        assertEquals(1, lowerRestGrid(280f, 120f).third); assertEquals("nearly two: two", 2, lowerRestGrid(280f, 232f).third)
    }

    /** 936: a card's free slots fill their box in rows and never push the words out. */
    @Test fun freeSlotsFillTheirBox() {
        assertEquals(1, lowerFreeRows(130f, 70f, 58f)); assertEquals(2, lowerFreeRows(230f, 70f, 66f)); assertEquals(3, lowerFreeRows(600f, 70f, 104f))
        for (h in 140..500 step 10) for (side in listOf(58f, 80f, 104f)) { val r = lowerFreeRows(h.toFloat(), 70f, side); assertTrue(r == 1 || r * (side + 10f) + 70f <= h) }
    }

    /** 936: the covers at the foot of the facts have one size per column, and stand only where they fit whole. */
    @Test fun coversUnderTheFactsKeepTheirSize() {
        assertEquals(0f, lowerAlikeRowHigh(186f, 90f, 22f)); assertEquals(0f, lowerAlikeRowHigh(100f, 300f, 22f))
        assertEquals(lowerAlikeRowHigh(186f, 130f, 22f), lowerAlikeRowHigh(186f, 400f, 22f)); assertTrue(lowerAlikeRowHigh(186f, 130f, 22f) > 70f)
        for (w in 120..460 step 20) for (h in 60..300 step 15) { val x = lowerAlikeRowHigh(w.toFloat(), h.toFloat(), 28f); assertTrue(x == 0f || x + 38f <= h && x * 0.72f * 3 + 12f <= w + 0.5f) }
    }

    /** 936: the binder's cards give the next one's three lines the room they need, by a little at most. */
    @Test fun cardsLeaveRoomForTheNextOne() {
        assertEquals(lowerCardWidth(480f, 190f, 12, 6f), lowerCardWidthOver(480f, 190f, 12, 6f, 0f))
        for (w in listOf(300f, 480f, 620f)) for (h in 120..320 step 10) for (n in listOf(4, 12, 40)) {
            val full = lowerCardWidth(w, h.toFloat(), n, 6f); val x = lowerCardWidthOver(w, h.toFloat(), n, 6f, 86f)
            assertTrue(x <= full && x >= full * 5f / 6f - 0.01f)
            if (x < full) { val cols = lowerFit(w, x, 6f); assertTrue((n + cols - 1) / cols * (x / 0.78f + 6f) + 86f <= h) }
        }
    }

    /** 936: a page of few covers stands in even rows, never smaller than before, inside its room; a longer list keeps its grid. Fails on 935 (3 + 1). */
    @Test fun fewCoversStandInEvenRows() {
        assertEquals("four: two and two", 2 to 2, lowerFewGrid(4, 186f, 200f).let { it.first to it.third })
        for (w in listOf(150f, 186f, 240f, 300f, 420f)) for (h in listOf(112f, 150f, 200f, 260f)) for (k in 1..14) {
            val (n, high, rows) = lowerFewGrid(k, w, h); val usual = lowerRestGrid(w, h)
            assertTrue("$k in $w x $h", high >= usual.second - 0.01f || k > usual.first * usual.third)
            assertTrue("room for all that were there", n * rows >= minOf(k, usual.first * usual.third))
            assertTrue("inside", rows * high + 6f * (rows - 1) <= h + 0.5f && n * high * 0.72f + 6f * (n - 1) <= w + 0.5f)
            if (k > usual.first * usual.third) assertEquals(usual, lowerFewGrid(k, w, h))
        }
    }

    /** 848: what stands under a short list: games not played yet, else the ones left alone longest; it doesn't depend on the one you're on, so nothing moves when you pick one. */
    @Test fun whatStandsUnderAShortList() {
        val keys = listOf("a", "b", "c", "d")
        assertEquals("Not played yet" to listOf(1, 3), lowerUntried(keys, mapOf("a" to 5L, "c" to 9L)))
        assertEquals("Not played for long" to listOf(2, 3, 0, 1), lowerUntried(keys, mapOf("a" to 5L, "b" to 7L, "c" to 1L, "d" to 2L)))
        assertTrue(lowerUntried(emptyList(), emptyMap()).second.isEmpty())
    }

    /** The four picks are four games, whatever the die says - and none of them the one you are on. */
    @Test fun thePicksAreDifferentGames() {
        val keys = ('a'..'f').map { it.toString() }; val last = mapOf("b" to 5L, "c" to 90L); val fav = setOf("b", "e")
        for (n in 0..5) {
            val p = lowerPicks(keys, 0, last, fav) { k -> n % k }
            assertEquals(LowerDice.entries.toList(), p.map { it.first }); assertEquals("$p", 4, p.map { it.second }.toSet().size); assertTrue("$p", p.none { it.second == 0 })
            assertEquals("the one longest ago", 1, p.first { it.first == LowerDice.OLDEST }.second)
        }
        assertEquals("a small library offers what it has", setOf(1), lowerPicks(listOf("a", "b"), 0, emptyMap(), emptySet()) { 0 }.map { it.second }.toSet())
    }

    /** The binder's cards are as large as all of them allow. */
    @Test fun theCardsFillTheirPage() {
        val w = lowerCardWidth(520f, 200f, 12, 6f)
        assertTrue("$w", w > 60f && lowerFit(520f, w, 6f) * lowerFit(200f, w / 0.78f, 6f) >= 12)
        assertEquals(58f, lowerCardWidth(520f, 200f, 200, 6f), 0f); assertEquals(50f, lowerCardWidth(300f, 100f, 90, 6f), 0f)
        assertEquals(112f, lowerCardWidth(520f, 200f, 2, 6f), 0f)
    }

    /** The scene below is a still one: nothing on the lower screen's ground runs a clock. */
    @Test fun theGroundIsStill() {
        val src = java.io.File("src/main/java/com/shelf/launcher/ui/LowerGround.kt").readText()
        assertTrue("LocalLiteEffects provides true" in src && "LocalSceneCovered provides true" in src)
        for (w in listOf("withFrameNanos", "rememberInfiniteTransition", "AnimatedContent")) assertTrue(w, w !in src)
    }
}
