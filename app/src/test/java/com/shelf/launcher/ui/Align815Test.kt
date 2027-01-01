package com.shelf.launcher.ui

import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 815 (local session, beside the cloud session's Fixes815Test): the shared strip under D498, the D496 alignment and a pure D491 check. */
class Align815Test {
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
        assertTrue(t.contains("widthIn(max = if (wideChips || i == keep.intValue) maxKept else maxChip)")) // (816, D494: wideChips is opt-in, default false)
        // 815b: the kept chip's width is followed inside one run (re-aim after each glide), never as a restart key - a growing
        // selected tab restarted the effect every frame and held 'All' off screen (RP Classic Library, 6650000)
        assertTrue(t.contains("LaunchedEffect(keep.intValue, viewW.intValue, count) {"))
        assertTrue(t.contains("snapshotFlow { listOf(keptW.intValue, laidOut.intValue, scroll.maxValue, if (scroll.isScrollInProgress) 1 else 0) }.collect {")) // (924: and whenever the strip rests)
        assertTrue(!t.contains("count, keptW.intValue)"))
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

    /** 815b (D496, KONKR x1.3): Hero tiles' title starts at the panel's edge, which is never a region it steps out of. */
    @Test fun theHeroTilesTitleTakesThePanelsEdgeWithoutAvoidingIt_D496() {
        val hero = com.shelf.launcher.data.HomeLayout.HERO_TILES
        val id = contentEdgeId(hero)
        try {
            PartRects.rootPx[id] = androidx.compose.ui.geometry.Rect(20f, 16f, 940f, 270f)
            assertTrue(categoryTitleEdgePx(hero) == 20f)
            assertFalse("the panel must not push the title out of it", id in PartRects.layoutIds(hero))
            assertTrue(categoryTitleEdgePx(com.shelf.launcher.data.HomeLayout.CHAN) == null) // Channel's centred grid as designed
        } finally { PartRects.rootPx.remove(id) }
    }
}
