package com.shelf.launcher.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Update 828: what the look through every layout, window and settings group turned up. */
class Fixes828Test {
    private fun src(n: String) = File("src/main/java/com/shelf/launcher/ui/$n").readText()

    @Test fun liveTilesSelectedWordStartsTheLineWhenTheOneBeforeHasNoRoom() { // D567
        // 640 dp wide: 'Super Nintendo Entertainment System' (570) before 'All' (60) - 'All' stood alone at the far right
        val ws = intArrayOf(570, 60, 250, 300)
        val r = LivePivot.rest(ws, first = 0, v = 1, ds = listOf(-1, 0, 1, 2), width = 580, hintRoom = 0)
        assertEquals(0f, r.xs[1], 0.5f)
        // a short one before still stands at the left edge, the selected word after it
        val r2 = LivePivot.rest(intArrayOf(120, 60, 250), first = 0, v = 1, ds = listOf(-1, 0, 1), width = 580, hintRoom = 0)
        assertEquals(120f, r2.xs[1], 0.5f)
    }

    @Test fun rentalShopLeavesNoBareWall() { // D568
        // (948: the same wall, in columns of their own width: ten columns wide, a tenth of one left free at its ends)
        fun cam(col: Int, last: Int): Float { val w = FloatArray(last + 1) { 1f }; return shopCamera(shopCenters(w, 0f), w, col, 10f, 0.1f) - 0.5f }
        assertEquals("a few cases stand in the middle", 1.5f, cam(0, 3), 0.001f)
        assertEquals("and stay put while you move", 1.5f, cam(3, 3), 0.001f)
        assertEquals("the first ones at the left edge", 4.4f, cam(0, 20), 0.001f)
        assertEquals("the last ones at the right edge", 15.6f, cam(20, 20), 0.001f)
        assertEquals("following in between", 9f, cam(9, 20), 0.001f)
    }

    /** 948 (owner: no games of different sizes in a row): a wide box gets a wider place; the boxes stand side by side with the same gap. */
    @Test fun rentalShopColumnsAreAsWideAsTheirCases() {
        val w = floatArrayOf(72f, 115f, 100f, 72f); val at = shopCenters(w, 9f)
        for (i in 1 until w.size) assertEquals("gap before $i", 9f, (at[i] - w[i] / 2f) - (at[i - 1] + w[i - 1] / 2f), 0.01f)
        for (a in listOf(0.7f, 1f, 1.4f)) assertTrue("a box of $a stands at ${minOf(1f, SHOP_WIDEST / a)} of the shelf", minOf(1f, SHOP_WIDEST / a) >= 0.8f)
        for (c in w.indices) { val m = shopCamera(at, w, c, 200f, 5f); assertTrue(m >= at[0] - 36f - 5f + 100f - 0.01f && m <= at[3] + 36f + 5f - 100f + 0.01f) }
    }

    @Test fun arcticRailShowsOnlyWholeEntries() { // D569
        for (h in listOf(360f, 411f, 480f, 540f, 720f)) for (fs in listOf(0.85f, 1f, 1.3f)) for (clock in listOf(true, false)) {
            val n = arcticRailRows(h.dp, fs, clock)
            assertTrue("$h x$fs: $n entries", n in 3..9)
            if (n > 3) assertTrue("$h x$fs: $n entries fit", n * 48f + 22f + (if (clock) 20f * fs else 0f) <= h)
        }
        assertEquals("a tall screen keeps its nine", 9, arcticRailRows(720.dp, 1f, true))
        // Settings is always there, and so is the one you're on
        for (n in 1..20) for (room in 3..9) for (sel in 0 until n) {
            val l = arcticRailShown(sel, n, room)
            assertTrue("$sel of $n in $room: $l", l.size == minOf(n, room) && n - 1 in l && sel in l && l == l.distinct().sorted())
        }
    }

    /** D575: a console's or category's name (some are long, some are yours) on one line in a plain Text is cut without a word at large text. */
    @Test fun aNameOnOneLineIsNeverSilentlyCut() {
        val names = Regex("titles\\.console|ConsoleNames\\.(display|label)|categoryLabel|current\\.console\\(")
        val safe = Regex("softWrap = false|[mM]arquee|fs\\(5f\\)") // (its own scaling: the Pocket camera's screen)
        val bad = (listOf("src/main/java/com/shelf/launcher/ui", "app/src/main/java/com/shelf/launcher/ui").map(::File).first { it.isDirectory }.listFiles()!!)
            .filter { it.extension == "kt" }.flatMap { f ->
                val s = f.readText()
                Regex("(?<![A-Za-z.])Text\\(").findAll(s).mapNotNull { m ->
                    var i = m.range.last + 1; var depth = 1
                    while (depth > 0 && i < s.length) { if (s[i] == '(') depth++ else if (s[i] == ')') depth--; i++ }
                    val call = s.substring(m.range.first, i)
                    if ("maxLines = 1" in call && names in call && safe !in call) "${f.name}:${s.substring(0, m.range.first).count { it == '\n' } + 1}" else null
                }.toList()
            }
        assertEquals("use FullText", emptyList<String>(), bad)
    }
    private operator fun String.contains(r: Regex) = r.containsMatchIn(this)

    /** D577: a console's logo in the app is an SVG; a plain AsyncImage leaves its place empty (Arctic's rail, Art library, Side menu). */
    @Test fun aConsolesLogoIsDrawnFromTheAppsOwnPictures() {
        for (f in listOf("StyleArctic.kt", "StyleArtLibrary.kt", "StyleSideMenu.kt")) {
            assertTrue(f, "StopMark(" in src(f)); assertFalse(f, Regex("(stop|stopNow|stopAt\\(0\\))\\?*\\.logo").containsMatchIn(src(f)))
        }
    }

    @Test fun aWideLogoInASmallPlaceBecomesTheShortName() { // D577
        assertEquals("GBA", markWords("GBA")); assertEquals("Mega\nDrive", markWords("Mega Drive")); assertEquals("PCE\nCD", markWords("PCE CD"))
        assertEquals(null, markWords("Intellivision")); assertEquals(null, markWords("Neo Geo CD"))
    }

    @Test fun oneOfSomethingIsNotPlural() { // D572 (Green core said '1 SYSTEMS')
        assertEquals("1 game", gamesCount(1)); assertEquals("0 games", gamesCount(0)); assertEquals("12 games", gamesCount(12))
        assertEquals("1 SYSTEM", countOf(1, "SYSTEM")); assertEquals("6 SYSTEMS", countOf(6, "SYSTEM"))
        assertEquals("1 app", countOf(1, "app")); assertEquals("2 apps", countOf(2, "app"))
    }

    @Test fun oneSettingOneSwitch() { // D571
        assertEquals("Arrows between pages: once on Screens", 1,
            Regex("title = \"Arrows between pages").findAll(src("SettingsDialog.kt") + src("ScreenLayoutsUi.kt")).count())
        // a group that names itself has no heading saying it again
        assertFalse(src("FrontendImportCard.kt").contains("SettingsHeading("))
        assertFalse(src("SettingsExtras.kt").contains("SettingsHeading(\"Your screenshots\")"))
        assertTrue("the layout's own clock is the one clock", src("StyleCustom.kt").contains("if (\"{time}\" in raw) OwnClock.Mark()"))
    }

    /** 948: a line that slides runs out softly at its end, and both slides use it. */
    @Test fun aSlidingLineEndsSoftly() {
        assertEquals(16f, slideEndPx(400f, 16f), 0.001f)
        assertEquals("a short place keeps its words", 5f, slideEndPx(40f, 16f), 0.001f)
        assertEquals(0f, slideEndPx(0f, 16f), 0.001f)
        fun src(n: String) = (java.io.File("src/main/java/com/shelf/launcher/ui/$n").takeIf { it.exists() } ?: java.io.File("app/src/main/java/com/shelf/launcher/ui/$n")).readText()
        assertTrue(src("FitText.kt").contains(".tallerThanItsPlace(pad).slideEnd()") && src("ScrollingName.kt").contains(".slideEnd().then(steadyRoom()).basicMarquee("))
    }

    /** 948: the second screen's four cards have covers of one size, whatever the covers' own shapes. */
    @Test fun theCardsCoversAreOneSize() {
        assertEquals(100f, lowerPickWidth(100f, 200f), 0.001f)
        assertEquals(72f, lowerPickWidth(100f, 100f), 0.001f)
    }

    /** 948 (D1035): the full Spotify player's cover leaves room for volume and the lower buttons on a 4:3 screen, and is never tiny or huge. */
    @Test fun theFullPlayersCoverLeavesRoomForItsButtons() {
        val art = com.shelf.launcher.ui.spotify.spotifyArtDp(480f)
        assertTrue(art + com.shelf.launcher.ui.spotify.SPOTIFY_CONTROLS_DP <= 480f)
        assertEquals(200f, com.shelf.launcher.ui.spotify.spotifyArtDp(900f), 0.01f)
        assertEquals(112f, com.shelf.launcher.ui.spotify.spotifyArtDp(300f), 0.01f)
    }

    /** 949 (D1037): Hero's page names stand in one row, closer together when narrow; only where even that is too wide they wrap. */
    @Test fun heroTabsStayInOneRow() {
        val names = listOf(340f, 320f, 300f); val gaps = listOf(14f, 12f, 10f)
        assertEquals(0, heroTabStep(400f, names, gaps, 4))
        assertEquals(1, heroTabStep(375f, names, gaps, 4))
        assertEquals(2, heroTabStep(335f, names, gaps, 4))
        assertEquals(2, heroTabStep(200f, names, gaps, 4))
    }

    /** 949 (D1038): Bubbles' facts two in a row, unknown ones left out. */
    @Test fun bubbleFactsStandInPairs() {
        val p = bubbleFactPairs(listOf("Played" to "2 h", "Last played" to null, "Released" to "1995", "Made by" to " ", "Kind" to "Puzzle"))
        assertEquals(listOf(listOf("Played" to "2 h", "Released" to "1995"), listOf("Kind" to "Puzzle")), p)
    }
}
