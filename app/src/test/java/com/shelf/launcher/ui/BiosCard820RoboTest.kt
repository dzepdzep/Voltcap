package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.BiosDb
import com.shelf.launcher.data.BiosFound
import com.shelf.launcher.data.BiosGrade
import com.shelf.launcher.data.BiosLine
import com.shelf.launcher.data.BiosReport
import com.shelf.launcher.data.BiosSetup
import com.shelf.launcher.data.BiosSlot
import com.shelf.launcher.data.BiosSource
import com.shelf.launcher.data.BiosStatus
import com.shelf.launcher.data.BiosTarget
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
import java.io.File

/** 820: the BIOS Manager's words and its list. PNGs in app/build/bios820/ with VOLTCAP_NOVAWIN set. CLOUD RENDER - never hardware evidence. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h1400dp-land-mdpi")
internal class BiosCard820RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun f(path: String, name: String, p: String, note: String, g: BiosGrade = BiosGrade.VERIFIED) =
        BiosFound(BiosSource(File("/storage/emulated/0/$path")), BiosDb.Sum(1, path, path), g, name, listOf(p), note)
    private fun s(path: String, what: String, optional: Boolean = false) = BiosSlot(path, what, optional, emptySet())

    private val usa = f("Download/old stuff/USA bios.bin", "scph5501.bin", "PS1", "PlayStation BIOS, USA")
    private val duck = BiosStatus(BiosTarget("DuckStation", "DuckStation", "PS1", emptyList(), any = "PS1", required = true, pick = "choose the folder as its BIOS folder in the settings"),
        listOf(BiosLine(s("scph5501.bin", "PlayStation BIOS, USA"), usa)))
    private val sega = BiosStatus(BiosTarget("RetroArch (Genesis Plus GX)", "RetroArch", "SegaCD",
        listOf(s("bios_CD_U.bin", "Sega CD BIOS, USA"), s("bios_CD_E.bin", "Mega CD BIOS, Europe")), needOne = true, required = true, places = listOf(File("/storage/emulated/0/RetroArch/system"))),
        listOf(BiosLine(s("bios_CD_U.bin", "Sega CD BIOS, USA"), null), BiosLine(s("bios_CD_E.bin", "Mega CD BIOS, Europe"), null)))
    private val gba = BiosStatus(BiosTarget("RetroArch (mGBA)", "RetroArch", "GBA", listOf(s("gba_bios.bin", "Game Boy Advance BIOS", true)), places = listOf(File("/storage/emulated/0/RetroArch/system"))),
        listOf(BiosLine(s("gba_bios.bin", "Game Boy Advance BIOS", true), null)))
    private val report = BiosReport(listOf(duck, sega, gba), listOf(usa, f("Download/gb_bios.bin", "gb_bios.bin", "GB", "Game Boy boot ROM")), listOf(listOf(usa, f("Backup/scph5501.bin", "scph5501.bin", "PS1", ""))),
        listOf(f("roms/bios/bios_CD_U.bin", "bios_CD_U.bin", "SegaCD", "The checksum is not the one emulators expect.", BiosGrade.WRONG)),
        listOf(f("Download/gb_bios.bin", "gb_bios.bin", "GB", "Game Boy boot ROM")))

    @Test fun theWordsSayWhatIsThereAndWhatIsMissing() {
        assertEquals("Ready, 1 file", BiosWords.state(duck))
        assertEquals("Missing: one of bios_CD_U.bin, bios_CD_E.bin", BiosWords.state(sega))
        assertEquals("Optional, none found", BiosWords.state(gba))
        assertEquals("Consoles without a BIOS they must have: 1. Good BIOS files found: 2.", BiosWords.summary(report))
        assertTrue(BiosWords.way(duck)!!, BiosWords.way(duck)!!.contains("In DuckStation, choose the folder"))
        assertEquals("Everything was in place already.", BiosWords.done(BiosSetup(0, 3, 0, 0, emptyList(), emptyList())))
        val d = BiosWords.done(BiosSetup(2, 0, 0, 1, listOf("/storage/emulated/0/RetroArch/system/gba_bios.bin"), listOf("/storage/emulated/0/x")))
        assertTrue(d, "2 files into Voltcap/BIOS" in d && "Left alone, a different file is there: RetroArch/system/gba_bios.bin." in d && "Couldn't be written: x." in d)
    }

    @Test fun deletingAsksAndKeepIsTheFirstKey() {
        var out = ""
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { BiosDeleteDialog(listOf(usa), onDelete = { out += "deleted" }, onDismiss = { out += "kept" }) } }
        compose.waitForIdle()
        val keep = compose.onNode(hasClickAction() and hasText("Keep")); val del = compose.onNode(hasClickAction() and hasText("Delete the file"))
        assertTrue(keep.fetchSemanticsNode().boundsInRoot.left < del.fetchSemanticsNode().boundsInRoot.left)
        assertTrue(compose.onAllNodes(hasText("Download/old stuff/USA bios.bin", substring = true)).fetchSemanticsNodes().isNotEmpty())
        keep.performSemanticsAction(SemanticsActions.OnClick); assertEquals("kept", out)
        del.performSemanticsAction(SemanticsActions.OnClick); assertEquals("keptdeleted", out)
    }

    @Test fun everyRowOpensAndNoTextIsCut() = check(1f, "x10")
    @Test fun everyRowOpensAndNoTextIsCutLargeText() = check(1.3f, "x13")

    private fun check(font: Float, name: String) {
        var view: android.view.View? = null
        var chosen = emptyList<BiosFound>()
        compose.setContent {
            view = androidx.compose.ui.platform.LocalView.current
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                val d = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(d.density, font)) {
                    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp)) { BiosReportList(report, onDelete = { chosen = it }) }
                }
            }
        }
        compose.waitForIdle()
        val rows = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes()
        assertEquals("three consoles, not right, duplicates, not needed", 6, rows.size)
        // The console that lacks something comes first.
        assertTrue(compose.onAllNodes(hasText("Missing: one of", substring = true), useUnmergedTree = true).fetchSemanticsNodes().single().boundsInRoot.top <
            compose.onAllNodes(hasText("DuckStation: Ready", substring = true), useUnmergedTree = true).fetchSemanticsNodes().single().boundsInRoot.top)
        for (w in listOf("Sega CD", "Game Boy Advance", "PlayStation", "Files that are not right: 1", "Duplicates: 1", "Good files not needed here: 1")) {
            compose.onNode(hasClickAction() and hasText(w)).performSemanticsAction(SemanticsActions.OnClick); compose.waitForIdle(); shadowOf(Looper.getMainLooper()).idle() }
        for (w in listOf("PlayStation BIOS, USA", "Mega CD BIOS, Europe", "Backup/scph5501.bin", "The checksum is not", "Download/gb_bios.bin"))
            assertTrue("shown: $w", compose.onAllNodes(hasText(w, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        // Every file of yours in the last three lists has its own Delete, which only asks for that file.
        val del = compose.onAllNodes(hasClickAction() and hasText("A deletes it, asks first", substring = true)).fetchSemanticsNodes().size
        assertEquals("wrong 1, duplicates 2, not needed 1", 4, del)
        compose.onNode(hasClickAction() and hasText("Backup/scph5501.bin", substring = true)).performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(listOf("/storage/emulated/0/Backup/scph5501.bin"), chosen.map { it.source.file.path })
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true).fetchSemanticsNodes().forEach { n ->
            val out = mutableListOf<TextLayoutResult>()
            n.config[SemanticsActions.GetTextLayoutResult].action?.invoke(out)
            val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }
            // (By the lines themselves: hasVisualOverflow compares the box, wrapped to its words, with the room it was offered.)
            out.forEach { r -> for (i in 0 until r.lineCount) {
                assertFalse("ellipsis: $t", r.isLineEllipsized(i))
                assertTrue("cut: $t", r.getLineRight(i) - r.getLineLeft(i) <= n.size.width + 1f && r.getLineBottom(i) <= n.size.height + 1f)
            } }
        }
        if (System.getenv("VOLTCAP_NOVAWIN") != null) File("build/bios820").apply { mkdirs() }.let { dir ->
            File(dir, "$name.png").outputStream().use { 
                val v = view!!; val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888); v.draw(android.graphics.Canvas(b))
                b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
