package com.shelf.launcher.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 810: the D457 - D475 batch and the remaining D445 cases, pure parts and source pins. */
class Fixes810Test {
    private fun src(name: String): String = (File("src/main/java/com/shelf/launcher/ui/$name").takeIf { it.exists() }
        ?: File("app/src/main/java/com/shelf/launcher/ui/$name")).readText()

    @Test fun tinyPlateFloorFollowsTheTextScale_D445() {
        assertEquals(NAME_PLATE_TINY_MIN, tinyPlateMin(1f), 0f) // x1.0: as before
        val x13 = tinyPlateMin(1.3f)
        assertTrue("x1.3 steps under 7.5 sp: $x13", x13 < NAME_PLATE_TINY_MIN)
        assertTrue("never smaller on screen than 115 % of x1.0's floor", x13 * 1.3f >= NAME_PLATE_TINY_MIN * 1.15f - 0.01f)
        assertEquals(6.5f, tinyPlateMin(3f), 0f) // never under 6.5 sp
    }

    @Test fun tinyPlateCondensesFurtherOnly_D445() {
        // 'SmackDown' 100 px in 70: 0.70 - faded at the general 0.78 floor, whole on a tiny plate
        assertNull(stillCondense(70, 100))
        assertNotNull(stillCondense(70, 100, NAME_PLATE_TINY_CONDENSE))
        assertTrue(NAME_PLATE_TINY_CONDENSE in 0.6f..STILL_CONDENSE_MIN)
        val s = src("StyleHomes.kt")
        assertTrue(s.contains("stillMin = if (tiny) NAME_PLATE_TINY_CONDENSE else STILL_CONDENSE_MIN"))
        assertTrue(s.contains("tinyPlateMin(fontScale)"))
    }

    @Test fun circuitPairHoldsItsWords_D468() {
        assertEquals(140f, circuitButtonsWidth(140.dp, 40.dp).value, 0f) // x1.0: Play's width as before
        assertEquals(2 * (66f + 16f) + 6f, circuitButtonsWidth(116.dp, 66.dp).value, 0.01f) // x1.3 'SETTINGS' 66 dp: each half holds it
    }

    @Test fun nightTagsTightenOnlyWhenNeeded_D470() {
        assertEquals(13f, nightTagSize(100.dp, 248.dp), 0f) // fits: as designed
        val k = nightTagSize(160.dp, 215.dp) // RP Classic x1.3: smaller, both together, the 18 dp slant sides kept
        assertTrue(k in 10f..12.9f)
        assertEquals(10f, nightTagSize(400.dp, 215.dp), 0f) // never under 10 sp
        assertTrue(src("StyleNightMenu.kt").contains("padding(horizontal = frameH * NIGHT_FRAME_SKEW)"))
    }

    @Test fun headerMovesUnderTheStatusOnlyWhenSqueezed_D471() {
        assertTrue(statusBeside(1000, 300, 400))
        assertTrue(!statusBeside(700, 400, 400))
        assertTrue(statusBeside(Int.MAX_VALUE, 400, 400))
        assertTrue(src("StyleTimeline.kt").contains("clearOfStatusOrBelow(need, 10.dp)"))
    }

    @Test fun noEllipsisInScrollingNames_D469() {
        val s = src("ScrollingName.kt")
        assertTrue(!s.contains("TextOverflow.Ellipsis"))
        assertTrue(src("HeroCarousel.kt").contains("info.logo?.takeUnless { StyleArtFailed.has(it) }"))
        assertTrue(src("HeroCarousel.kt").contains("FullTextOrShort(line(info.console), line(shortConsole)"))
    }

    @Test fun pocketTextIsDotExact_D464() {
        val s = src("PocketShared.kt")
        assertTrue(s.contains("Density(density, fontScale)) { (u * dots).toSp() }"))
        assertTrue(s.contains("LocalDensity.current.fontScale)"))
    }

    @Test fun failedArtIsRememberedThenRetried_D451() {
        StyleArtFailed.clear()
        StyleArtFailed.note("file:///gone.png", now = 1_000L)
        assertTrue(StyleArtFailed.has("file:///gone.png", now = 2_000L))
        assertTrue(!StyleArtFailed.has("file:///gone.png", now = 1_000L + StyleArtFailed.RETRY_MS))
        assertTrue(!StyleArtFailed.has("file:///other.png", now = 2_000L))
        StyleArtFailed.clear()
    }

    @Test fun statusTypeReadsOnItsGround_D473() {
        val cream = androidx.compose.ui.graphics.Color(0xFFF3ECDD)
        val gold = com.shelf.launcher.ui.theme.Ds.gold
        val fixed = statusReadable(gold, cream, 3f)
        assertTrue("gold on cream reaches 3:1", com.shelf.launcher.ui.theme.contrastRatio(fixed, cream) >= 3f)
        val grey = androidx.compose.ui.graphics.Color(0xFF8E959E)
        val orange = androidx.compose.ui.graphics.Color(0xFFB8641A)
        assertTrue(com.shelf.launcher.ui.theme.contrastRatio(statusReadable(orange, grey, 4.5f), grey) >= 4.5f)
        // a colour that already reads is kept
        val dark = androidx.compose.ui.graphics.Color(0xFF161616)
        assertEquals(androidx.compose.ui.graphics.Color.White, statusReadable(androidx.compose.ui.graphics.Color.White, dark, 4.5f))
        val h = src("HomeChrome.kt")
        assertTrue(h.contains("ReturnTrophy(trophyCount, trophyGold, ink, onTrophy)"))
        assertTrue(h.contains("\"\$count\", color = ink,"))
        assertTrue(h.contains("\"\$points\", color = pointsInk,"))
    }

    @Test fun batteryPercentOutlastsThePoints_D456() {
        val h = src("HomeChrome.kt")
        // (812: one rule for compact and the whole-bar reveal - statusPercentShown / statusPointsShown, Fixes812Test)
        assertTrue(h.contains("statusPercentShown(bar.showPercent, level, widthDp < 520, voltGauge)) FullText(\"\${battery.percent}%\""))
        assertTrue(h.contains("statusPointsShown(widthDp, level) && OwnProfile.count == 0"))
    }

    @Test fun alignmentPreviewShowsWhatClassicDraws_D452_D453() {
        assertTrue(!TextAlignPrefs.classicLineShown(com.shelf.launcher.data.TitlePlacement.INSIDE, focusedWide = true, pinnedFirst = false)) // the banner names it
        assertTrue(TextAlignPrefs.classicLineShown(com.shelf.launcher.data.TitlePlacement.INSIDE, focusedWide = false, pinnedFirst = false))
        assertTrue(!TextAlignPrefs.classicLineShown(com.shelf.launcher.data.TitlePlacement.HIDDEN, focusedWide = false, pinnedFirst = false))
        assertTrue(src("SettingsDialog.kt").contains("TextAlignPrefs.classicPreview(TextAlignPrefs.classicDrawn, classicLine,")) // (812: what the row drew)
        assertTrue(SettingsIndex.all.any { it.label.startsWith("Alignment") && it.subpage == "Name & logo" })
    }

    @Test fun accentChipFocusAndRowEdge_D454_D455() {
        val d = src("DialogChrome.kt")
        assertTrue(d.contains("if (volt && !filled) base.voltFocus("))
        assertTrue(d.contains("filled = accent && enabled"))
        assertTrue(d.contains("FocusDirection.Right) cancelFocusChange()"))
    }

    @Test fun gradersSeeWhatTheOwnerSaw_D474() {
        // the Hub's icons and Case stacks' tools are buttons to accessibility and the QA dump (clashcheck: under the status)
        assertTrue(src("StyleConsoleHomes.kt").contains(".semantics { onClick(label = s.label) { StyleNav.tapped(StyleNav.Zone.TOP, i); click(); true } }"))
        assertTrue(src("StacksArch.kt").contains(".semantics { onClick(label = t.label) { StyleNav.tapped(StyleNav.Zone.TOP, i); click(); true } }"))
        // decoration the owner approved / a board's printing
        assertTrue(src("StyleNightMenu.kt").contains(".semantics { this[QaClip.Decor] = true }"))
        assertTrue(src("StyleCircuit.kt").contains(".semantics { this[QaClip.Decor] = true }"))
        val q = src("QaClip.kt")
        assertTrue(q.contains("if (under(n, Decor)) sb.append(\"\\\"decor\\\":true,\")"))
        assertTrue(q.contains("if (under(n, Slides)) sb.append(\"\\\"slides\\\":true,\")"))
    }

    @Test fun moreNamesWholeAndOnce_D463_D474() {
        assertTrue(src("StyleMagazine.kt").contains("StyleArt(c, g, Modifier.fillMaxSize(), showPlate = false)"))
        assertTrue(src("StyleArcade.kt").contains("else nightShortConsole(g.platform, titles.console(g.platform)).uppercase()"))
        assertTrue(src("StyleLibrary.kt").contains("minSize = 8.sp, maxLines = 2, fontWeight = FontWeight.SemiBold, wholeWords = true, slideWhenCut = true)"))
    }

    @Test fun galleryFindingsStayFixed() {
        // a block clears only what really meets the cluster (Cover details' head is the left part of the top)
        assertEquals(0, statusOverlap(left = 30f, width = 300f, rootW = 960f, pad = 380f, clusterLeft = false))
        assertEquals(150, statusOverlap(left = 30f, width = 700f, rootW = 960f, pad = 380f, clusterLeft = false))
        assertEquals(100, statusOverlap(left = 20f, width = 300f, rootW = 960f, pad = 120f, clusterLeft = true))
        // Spotlight's menu icons: spread while each share holds an icon, else the strip (they shrank to dots at x1.3 crowded)
        assertTrue(spotIconsSpread(400.dp, 6, 30.dp))
        assertTrue(!spotIconsSpread(200.dp, 8, 30.dp))
        assertTrue(src("StyleCoverDetails.kt").contains("clearOfStatusWhereItMeets(COVER_HEAD_MIN)"))
        assertTrue(src("StyleConsoleHomes.kt").contains("clearOfStatusOrBelow(RESUME_TOP_MIN)"))
        assertTrue(src("StyleConsoleHomes.kt").contains("WholeChipRow(icons.size, lit, modifier, spacing = 14.dp"))
        // no plain cut console line in Circuit's readout
        assertTrue(src("StyleCircuit.kt").contains("ConsoleNames.short(g.platform).uppercase() + \"  ·  \" + played"))
    }
}
