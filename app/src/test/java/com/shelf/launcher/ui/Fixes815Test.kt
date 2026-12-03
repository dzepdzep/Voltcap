package com.shelf.launcher.ui

import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 815: the remaining confirmed stabilization defects (D485, D486, D456, D491, D496, D498). */
class Fixes815Test {
    private fun ctx(g: Game, art: GameArt?) = StyleCtx(
        LauncherUiState(games = listOf(g)), listOf(g), 0, art?.let { mapOf(g.stableKey to it) } ?: emptyMap(), emptyList(),
        StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {}),
        CardArtType.COVER, false, emptyList(), -1, "")

    @Test fun aFailedPictureCarriesTheNameOnItsPlateOnly_D491() {
        StyleArtFailed.clear()
        val g = Game("QA Case PS3", "PS3", 1, SourceType.ROM, romPath = "/r/ps3.iso")
        val c = ctx(g, GameArt(gridUrl = "file:///gone.png", heroUrl = null))
        // A link that has not failed: StyleArt draws the picture, the caller's caption names it.
        assertFalse(c.nameOnPicture(g, wide = false))
        assertFalse(c.nameOnPicture(g, wide = true))
        // It failed: StyleArt draws the name plate (D451), so the caption would be the second name (D491; 814 said false here).
        StyleArtFailed.note("file:///gone.png")
        assertTrue(c.nameOnPicture(g, wide = false))
        assertTrue(c.nameOnPicture(g, wide = true))
        // No art at all, and apps (their icon), as before.
        assertTrue(ctx(g, null).nameOnPicture(g, wide = true))
        val app = Game("Files", "Android", 1, SourceType.APP, packageName = "com.files")
        assertFalse(ctx(app, null).nameOnPicture(app, wide = true))
        StyleArtFailed.clear()
    }

    @Test fun theSelectedChipMayTakeTheWholeStripClearOfTheFades_D498() {
        // RP Classic x1.3 Pocket Quest: a 316 px strip, 52 px fades. Before: every chip capped at 316 - 2 x 52 = 212 px.
        val view = 316; val fade = StripScroll.fadePx(112f, view)
        assertTrue(fade > 50f)
        // A normal chip keeps the full fades.
        assertTrue(StripScroll.keptFade(fade, view, 150) == fade)
        assertTrue(StripScroll.keptFade(fade, view, 0) == fade)
        // The selected 'Sega Mega Drive / Genesis' tab takes 300 px: the fades give way to the 8 px it leaves ...
        val m = StripScroll.keptFade(fade, view, 300)
        assertTrue(m == 8f)
        // ... and the strip stands it whole between them, wherever the strip was scrolled to.
        for (cur in listOf(0, 200, 400, 900)) {
            val t = StripScroll.target(left = 600, width = 300, viewW = view, cur = cur, margin = m.toInt())
            assertTrue("cur=$cur", 600 - t >= m.toInt() && 600 + 300 - t <= view - m.toInt())
        }
        val src = java.io.File("src/main/java/com/shelf/launcher/ui/WholeChipRow.kt").takeIf { it.exists() }
            ?: java.io.File("app/src/main/java/com/shelf/launcher/ui/WholeChipRow.kt")
        val t = src.readText()
        assertTrue(t.contains("widthIn(max = if (i == keep.intValue) maxKept else maxChip)"))
        assertTrue(t.contains("LaunchedEffect(keep.intValue, viewW.intValue, count, keptW.intValue)"))
    }

    @Test fun theRevealKeepsTheBatteryPercentWithTheVoltGauge_D456() {
        // Arcade (Volt gauge) revealed on the RP Classic (620 dp) / KONKR x1.3 (narrow): 814 dropped the % from level 2 / narrow.
        for (level in 0..3) assertTrue("level $level", statusPercentShown(true, level, voltGauge = true))
        assertFalse(statusPercentShown(true, 4, voltGauge = true))
        for (level in 0..4) assertTrue(statusPercentShown(true, level, voltGauge = false))
        // Never the points without the %.
        for (w in listOf(400, 620, 1240)) for (level in 0 until STATUS_LEVELS) for (v in listOf(true, false))
            if (statusPointsShown(w, level)) assertTrue(statusPercentShown(true, level, v))
    }

    /** D496: Hero tiles rest at HERO_TILE_REST of their slot, so the grid is spread until the first and last resting frames meet the panel's edges. */
    @Test fun theHeroTileGridMeetsThePanelEdgesAtRest_D496() {
        val rest = (1f - HERO_TILE_REST) / 2f
        val (left, gap) = gridSpread(300f, 60f, 8f, 4, rest)
        val inset = rest * 60f
        assertTrue("first frame at the edge: ${left + inset}", kotlin.math.abs(left + inset) < 0.01f)
        val lastRight = left + 3 * (60f + gap) + 60f - inset
        assertTrue("last frame at the edge: $lastRight", kotlin.math.abs(lastRight - 300f) < 0.01f)
        assertTrue("never tighter than the design gap", gridSpread(200f, 60f, 8f, 4, rest).second >= 8f)
        val src = (java.io.File("src/main/java/com/shelf/launcher/ui/StyleHeroTiles.kt").takeIf { it.exists() }
            ?: java.io.File("app/src/main/java/com/shelf/launcher/ui/StyleHeroTiles.kt")).readText()
        assertTrue(src.contains("restEdge = (1f - HERO_TILE_REST) / 2f") && src.contains(".alignEdgeTag(\"tile\")"))
    }
}
