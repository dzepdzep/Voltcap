package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** 875: small things seen while looking through every layout preset. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h360dp-land-xhdpi")
class Polish875RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun src(f: String) = File("src/main/java/com/shelf/launcher/$f").readText()

    /** Pocket ribbon: "Game Boy Advance · 1997 · Played 4 days ago" slid with the tops of its letters cut off. */
    @Test fun aSlidingLineKeepsTheTopsOfItsLetters() {
        lateinit var view: android.view.View
        val text = "HHHHHHHHHHHH HHHHHHHHHHHH HHHHHHHHHHHH"
        compose.setContent {
            view = LocalView.current
            Box(Modifier.fillMaxSize().background(Color.White)) {
                Box(Modifier.offset(20.dp, 40.dp).width(600.dp)) { FullText(text, Color.Black, 20.sp, autoFit = false, lineHeight = 12.sp, reserve = false) }
                Box(Modifier.offset(20.dp, 140.dp).width(120.dp)) { FullText(text, Color.Black, 20.sp, autoFit = false, lineHeight = 12.sp, reserve = false) }
            }
        }
        compose.waitForIdle()
        val bmp = android.graphics.Bitmap.createBitmap(view.width, view.height, android.graphics.Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { view.draw(android.graphics.Canvas(bmp)) }
        fun ink(from: Int, to: Int): IntRange { // the rows with letters
            val rows = (from until to).filter { y -> (44 until 200).any { x -> android.graphics.Color.red(bmp.getPixel(x, y)) < 90 } }
            return rows.first()..rows.last()
        }
        val still = ink(0, 180); val slides = ink(200, 380)
        assertEquals("the letters' height", still.last - still.first, slides.last - slides.first)
        assertEquals("the line they stand on", still.last + 200, slides.last)
    }

    private val tile = IntSize(340, 260)
    private val cart = ArtSpot(IntRect(IntOffset(20, 40), IntSize(300, 180)))
    private fun console(w: Int) = BadgeBox(BadgeKind.CONSOLE, Alignment.TopStart, 6, 6, w, 36)
    private val count = BadgeBox(BadgeKind.PROGRESS, Alignment.TopEnd, 6, 6, 190, 34)

    @Test fun theCountLeavesACartridgesLabelAlone() {
        val low = countAtTheFoot(listOf(console(260), count), tile, cart, 12)
        assertEquals(Alignment.BottomEnd, low.first { it.kind == BadgeKind.PROGRESS }.align)
        val r = badgeRect(badgeOnArt(low.first { it.kind == BadgeKind.PROGRESS }, tile, cart), tile, LayoutDirection.Ltr)
        assertEquals("half over its foot", cart.rect.bottom, r.center.y)
        // Beside a short badge it stays where it was; and without a piece on the tile nothing changes.
        val beside = listOf(console(80), count); assertSame(beside, countAtTheFoot(beside, tile, cart, 12))
        val flat = listOf(console(260), count); assertSame(flat, countAtTheFoot(flat, tile, null, 12))
        // A piece too flat for one above and one below.
        val thin = ArtSpot(IntRect(IntOffset(20, 100), IntSize(300, 40))); assertSame(flat, countAtTheFoot(flat, tile, thin, 12))
        assertTrue("countAtTheFoot(all, t, a, gap, dir)" in src("ui/BadgeLane.kt"))
    }

    @Test fun noDotIsLeftAtALinesEnd() {
        val bits = listOf("Game Boy Advance", "1997", "Adventure", "5 h 15 min")
        assertEquals("Game Boy Advance  ·  1997  ·  Adventure\n5 h 15 min", dottedBreak(bits) { it.length <= 42 })
        assertEquals("Game Boy Advance  ·  1997\nAdventure  ·  5 h 15 min", dottedBreak(bits) { it.length <= 30 })
        assertFalse('\n' in dottedBreak(bits) { true })
        assertEquals("SNES", dottedBreak(listOf("SNES", "")) { false })
    }

    @Test fun nothingWashedOutBehindACoverOnPanels() {
        // (866 took it away; 872 turned Whole covers off, and it was back)
        assertTrue("if (c.cover(g) == null) {" in src("ui/StylePanels.kt"))
        assertFalse("wholeCovers()" in src("ui/StylePanels.kt"))
    }

    @Test fun aSongWithoutACoverShowsItsNote() {
        val art = src("ui/MusicPlayer.kt").substringAfter("internal fun AlbumArt(").substringBefore("\n@Composable")
        assertTrue("LocalPlayerInk.current" in art); assertFalse("Color.White" in art)
        assertTrue("MusicNote" in src("ui/PocketShared.kt"))
    }

    /** The TV room's Options panel shows one row at a time: each row is a little taller than it, and Down needed two presses for every one. */
    @Test fun aRowBarelyTallerThanASmallPanelTakesOnePress() {
        assertEquals(0f, pageRowStep(0f, 73f, 63f, 302, more = true, dir = 1, slack = 16f), 0f)
        assertEquals("a long story is still read first", 37.8f, pageRowStep(0f, 200f, 63f, 302, more = true, dir = 1, slack = 16f), 0.01f)
        assertEquals("the page's last row still shows its end", 10f, pageRowStep(0f, 73f, 63f, 10, more = false, dir = 1, slack = 16f), 0f)
    }

    @Test fun thePocketStripsKeysEndBeforeTheTime() = assertTrue(STRIP_KEYS_X + 2 * STRIP_KEYS_STEP + 12f <= STRIP_TIME_X)
}
