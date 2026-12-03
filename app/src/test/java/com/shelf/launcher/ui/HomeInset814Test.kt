package com.shelf.launcher.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 814 (owner, 3 Dec 2026): Classic / Voltcap row - the title, metadata, Play button, the first category pill and the first game
 * card share ONE left edge (HomeInset). On 812 (KONKR x1.0, QaClip): title 24 px, 'All' pill 12 px, focused card 9 px - three
 * independent paddings (header 16 / 24 dp, dockTextStart's max(card gap, 8 dp), GameDock's max(gap, 6 dp) / 0 dp).
 * The source checks fail on the 812 code.
 */
class HomeInset814Test {
    private fun src(name: String): String = (File("src/main/java/com/shelf/launcher/ui/$name").takeIf { it.exists() }
        ?: File("app/src/main/java/com/shelf/launcher/ui/$name")).readText()

    @Test fun insetIsTheHeadersOwnValue() {
        // the handhelds (KONKR 640 dp at x1.0, ~556 dp at x1.3; RP Classic) - and wide screens
        assertEquals(16.dp, HomeInset.inset(640))
        assertEquals(16.dp, HomeInset.inset(556))
        assertEquals(16.dp, HomeInset.inset(699))
        assertEquals(24.dp, HomeInset.inset(700))
        assertEquals(24.dp, HomeInset.inset(1280))
        assertTrue("a strip gap that reads as room", HomeInset.stripGap >= 6.dp)
    }

    @Test fun everyPartReadsTheSharedInset() {
        val dock = src("GameDock.kt")
        // the text over the row (strip start, category label, name line, info panel) = the inset
        val tStart = dock.substringAfter("internal fun dockTextStart(): Dp").substringBefore("\n/**")
        assertTrue(tStart.contains("homeContentInset()"))
        assertFalse("no own card-gap rule left in dockTextStart", tStart.contains("maxOf(cardEdge, 8.dp)"))
        // the row's first card at its resting place (left end) = the inset, framed or not
        val fx = dock.substringAfter("val focusX = ").substringBefore("// Enough covers")
        assertTrue(fx.contains("homeContentInset()"))
        assertFalse(fx.contains("maxOf(baseSpacing, 6.dp)"))
        // the game header's side padding = the inset
        val ls = src("LauncherScreen.kt")
        val header = ls.substringAfter("fun HomeHeaderBlock(").substringBefore("slots = only == null")
        assertTrue(header.contains("padding(horizontal = homeContentInset())"))
        assertFalse(header.contains("if (compactHeader) 16.dp else 24.dp"))
        // the strip: the same gap above (after the header) and below (the user's spacing added), its right margin = the inset
        assertTrue(ls.contains("Spacer(Modifier.height(HomeInset.stripGap))"))
        assertTrue(ls.contains("bottomGap = HomeInset.stripGap + state.appearance.infoSpacing.dp.dp"))
        assertTrue(src("HomeChrome.kt").contains("endPadding = if (align == Alignment.Start && edge == null) homeContentInset()"))
    }
}
