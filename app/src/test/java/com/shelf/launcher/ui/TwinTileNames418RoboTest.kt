package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
 * 801 (D418 - S1 / S2 re-run 2, KONKR x1.3: Twin icons tiles without art read 'Mario K', 'Pokem', 'Shadow' - the console badge's
 * band left the name one readable line in a ~44 dp tile). 800 gave small plates 3 dp padding and a 7.5 sp floor; the owner's choice
 * "More room" (801) also drops the console badge and its band on a small square tile without art. Typical names (two or three
 * words) are whole on such a tile at x1.3; a very long one may end in a soft fade (marked as sliding), never broken inside a word.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class TwinTileNames418RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    @Test fun theTileDropsTheBadgeAndBandWhenRoomy() {
        // (the tile path: a roomy tile's plate gets no badge lane - no band - and its console badge stays out)
        val src = java.io.File("src/main/java/com/shelf/launcher/ui/StyleHomes.kt").takeIf { it.exists() }
            ?: java.io.File("app/src/main/java/com/shelf/launcher/ui/StyleHomes.kt")
        val s = src.readText()
        assertTrue(s.contains("StyleNamePlate(titles.display(g.name), lane = if (roomy) null else lane, small = roomy)")) // (811: inside the else branch, after the Automatic plate)
        assertTrue(s.contains("if (!roomy) ConsoleBadge(g.platform, packageName = g.packageName)"))
        // (804: nor its corner chips - the progress chip sat on the roomy plate's name on the device)
        assertTrue(s.contains("if (!roomy) StyleProgressChip(c, g, nameShare = if (noArt) nameShare.floatValue else 0f, wide = wide || noArt)")); assertTrue(s.contains("if (!roomy) StyleMetacriticChip(c, g)"))
        // (808, D445: also a tile where the name would not fit under the console badge's band takes the roomy plate)
        assertTrue(s.contains("val roomy = noArt && (smallTile || namePlateRoomy(true, minOf(maxWidth, maxHeight)) || needRoom)"))
        // (802: the Twin tray is laid out large and drawn scaled to fit - its tiles say they are small; the size test never fired there)
        val twin = java.io.File(src.parentFile, "TwinIcons.kt").readText()
        assertTrue(twin.contains("StyleArt(c, g, Modifier.fillMaxSize(), square = true, corner = 7.dp, smallTile = true)"))
    }

    @Test fun onlySmallTilesWithoutArtGetTheRoom() {
        assertTrue(namePlateRoomy(true, 44.dp)); assertTrue(namePlateRoomy(true, 55.9.dp))
        assertFalse(namePlateRoomy(true, 56.dp)); assertFalse(namePlateRoomy(true, 120.dp)) // bigger tiles keep their badge and band
        assertFalse(namePlateRoomy(false, 44.dp)) // a tile with art keeps its badge
        assertFalse(namePlateRoomy(true, 0.dp)) // not measured yet
    }

    @Test fun aNameThatWontFitUnderTheBandTakesTheRoomyPlate808() {
        // 808 (D445, KONKR x1.3 Fill: "SUPER MARIO 3D LAND" faded at the plate's edge under the band on a mid-size tile)
        var tight = true; var roomyBig = false; var noBadges = false; var shortOk = false
        compose.setContent {
            val m = androidx.compose.ui.text.rememberTextMeasurer()
            val st = androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Black)
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides Density(1f, 1.3f)) {
                val d = androidx.compose.ui.platform.LocalDensity.current
                tight = namePlateFitsUnderBand("The Legend of the Extraordinarily Long Subtitle Chronicles", 70.dp, 70.dp, m, st, d, badges = true)
                roomyBig = namePlateFitsUnderBand("Super Mario 3D Land", 220.dp, 220.dp, m, st, d, badges = true)
                shortOk = namePlateFitsUnderBand("Tetris", 90.dp, 90.dp, m, st, d, badges = true)
                // (809: with no band the name is still measured - a long one on a small tile takes the roomy plate too)
                noBadges = namePlateFitsUnderBand("Tetris", 70.dp, 70.dp, m, st, d, badges = false) &&
                    !namePlateFitsUnderBand("The Legend of the Extraordinarily Long Subtitle Chronicles", 70.dp, 70.dp, m, st, d, badges = false)
            }
        }
        compose.waitForIdle()
        assertFalse("a long name on a small tile does not fit under the band", tight)
        assertTrue("a big tile keeps its badge and band", roomyBig)
        assertTrue("a short name fits", shortOk)
        assertTrue("no console badges: no band - a short name fits, a very long one still gets the room", noBadges)
    }

    private val typical = listOf("Mario Kart 64", "Mario Kart DS", "Pokemon Silver", "Pokemon Emerald", "Super Metroid", "Tetris", "Golden Sun")
    private val long = listOf("Shadow Of The Colossus", "Super Mario 3D Land", "Sonic The Hedgehog")

    @Test fun smallTwinTilesShowTypicalNamesWhole() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val d = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides Density(d.density * 1.15f, d.fontScale * 1.3f)) {
                Row { for (n in typical + long) Box(Modifier.size(60.dp)) { StyleNamePlate(n, lane = null, small = true) } } // (the device: ~60 dp laid out, drawn smaller; 10 x 60 dp fit the 640 dp test screen)
            }
        }
        repeat(8) {
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
        }
        val nodes = compose.onAllNodes(SemanticsMatcher("text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
            .fetchSemanticsNodes()
        val found = mutableListOf<String>()
        val shownWhole = mutableSetOf<String>()
        for (n in nodes) {
            val rs = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(rs)
            val r = rs.firstOrNull() ?: continue
            val t = r.layoutInput.text.text
            if (brokenWord(r)) found += "'$t' broken inside a word"
            val slides = n.config.getOrNull(QaClip.Slides) == true
            if (!slides && !r.hasVisualOverflow) shownWhole += t
            if (!slides && r.hasVisualOverflow) found += "'$t' cut without being marked (lines ${r.lineCount}, size ${r.size}, " +
                "ovW ${r.didOverflowWidth} ovH ${r.didOverflowHeight}, c ${r.layoutInput.constraints}, max ${r.layoutInput.maxLines}, font ${r.layoutInput.style.fontSize})"
        }
        for (t in typical) if (t !in shownWhole) found += "'$t' not whole on a small Twin tile"
        found.forEach { println("TWIN418 $it") }
        assertEquals("Twin tile names:\n" + found.joinToString("\n"), emptyList<String>(), found)
    }
}
