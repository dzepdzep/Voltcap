package com.shelf.launcher.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 808 / 809: the R0 findings of the 806 hardware re-run (D446 - D450), pure parts and source pins. */
class Fixes809Test {
    // (816, D502: line endings normalised - a Windows autocrlf checkout has CRLF; the pins below span lines and stay exact)
    private fun src(name: String): String = (File("src/main/java/com/shelf/launcher/ui/$name").takeIf { it.exists() }
        ?: File("app/src/main/java/com/shelf/launcher/ui/$name")).readText().replace("\r\n", "\n")

    @Test fun nightPanelEndsAtAWholeFactRow_D447() {
        assertEquals(300, nightSnapViewport(300, listOf(60, 120, 180, 240))) // everything fits: the room as it is
        assertEquals(300, nightSnapViewport(300, emptyList())) // not measured yet
        assertEquals(240, nightSnapViewport(300, listOf(60, 120, 180, 240, 330))) // a row would cross the edge: end before it
        assertEquals(300, nightSnapViewport(300, listOf(100, 400))) // whole rows would leave under half: the room as it is
        assertEquals(300, nightSnapViewport(300, listOf(320))) // not one whole row fits: the room as it is
        val s = src("WinScenes.kt")
        assertTrue(s.contains("nightSnapViewport(c.maxHeight, statEnds.values.toList())"))
    }

    @Test fun nightFactsStackOnlyWhereTheyMust_D447() {
        // KONKR x1.3: a 63 dp label column, 60 dp beside it
        assertFalse(nightRowStacks(labelWordW = 40.dp, labelW = 63.dp, valueWordAtMin = 10.dp, beside = 60.dp)) // MAKER  —
        assertTrue(nightRowStacks(labelWordW = 62.dp, labelW = 63.dp, valueWordAtMin = 10.dp, beside = 60.dp)) // ACHIEVED can't stand in its column
        assertTrue(nightRowStacks(labelWordW = 40.dp, labelW = 63.dp, valueWordAtMin = 70.dp, beside = 60.dp)) // 'PlayStation' can't fit beside
        assertTrue(nightRowStacks(labelWordW = 30.dp, labelW = 63.dp, valueWordAtMin = 10.dp, beside = 30.dp)) // under 32 dp beside
        assertFalse(nightRowStacks(labelWordW = 30.dp, labelW = 52.dp, valueWordAtMin = 10.dp, beside = 43.dp)) // KONKR x1.3's narrow panel: '—' beside
        assertTrue(src("WinScenes.kt").contains("if (nightRowStacks(labelWordW, labelW, valueWord, maxWidth - labelW)) Column("))
        assertFalse(src("WinScenes.kt").contains("|| maxWidth - labelW < 96.dp) Column("))
    }

    @Test fun storageSaveLineIsNeverLeftOut_D448() {
        assertTrue(statusFits(40, 40)); assertFalse(statusFits(41, 40)); assertTrue(statusFits(0, 0))
        val s = src("WinScenes.kt")
        assertTrue(s.contains("StatusFitsOrMoves(onNoRoom = { statusLeft.value = true }) { StorageStatusLine(ctx, live) }"))
        assertTrue(s.contains("if (statusLeft.value && ctx.chips.isNotEmpty()) StorageStatusLine(ctx, live)"))
        assertFalse("808's give-way is withdrawn", s.contains("storageStatusGivesWay"))
    }

    @Test fun statusBarTapTargetsAreAtLeast24dpAndTakeNoRoom_D450() {
        assertEquals(24.dp, STATUS_TOUCH_MIN)
        assertEquals(48 to 48, statusTouchBox(40, 30, 48)); assertEquals(60 to 48, statusTouchBox(60, 20, 48)); assertEquals(60 to 50, statusTouchBox(60, 50, 48))
        val a = src("AccessoryStatus.kt")
        assertTrue(a.contains("layout(natW, natH) { p.place((natW - w) / 2, (natH - h) / 2) }")) // the bar sees the piece's own size
        // (815b, D486: in Settings' preview the chip is a picture - no focus stop, no tap; the touch area still comes first)
        assertTrue(a.contains("Modifier.statusTouchArea()\n            .then(if (preview) Modifier.focusProperties { canFocus = false } else Modifier)"))
        assertTrue(a.contains(".clickable(enabled = !preview, interactionSource = source, indication = null)"))
        assertTrue(a.contains(".wrapContentSize().clip(shape).focusRing(focused, shape).indication(source")) // the look stays its size
        val hc = src("HomeChrome.kt")
        assertTrue(hc.contains("modifier = Modifier.statusTouchArea().tapOnly(onSearchButtonClick).wrapContentSize().size(look.iconSize))"))
        assertTrue(hc.contains("Row(Modifier.statusTouchArea().tapOnly(onNotifications).wrapContentSize()"))
        assertFalse(hc.contains("heightIn(min = STATUS_TOUCH_MIN)")) // 808's taller bar is withdrawn
    }

    @Test fun arcadeFacesAndTitleAreasAreMarkedForTheQaDump_D449_D445() {
        assertTrue(src("ArcadeCabinets.kt").contains("if (QaClip.litMarks) Modifier.semantics { this[QaClip.Tilted] = true }"))
        val q = src("QaClip.kt")
        assertTrue(q.contains("if (tilted(n)) sb.append(\"\\\"tilt\\\":true,\")"))
        assertTrue(q.contains("if (underLit(n)) sb.append(\"\\\"lit\\\":true,\")")); assertTrue(q.contains("if (under(n, Title)) sb.append(\"\\\"title\\\":true,\")"))
        assertTrue(src("QaTrace.kt").contains("QaClip.litMarks = true"))
        assertTrue(src("StyleIconBar.kt").contains("Modifier.semantics { this[QaClip.Title] = true }"))
    }

    @Test fun greenCoreHeaderTracksThenShortensBeforeItSlides_D446() {
        val g = src("StyleGreenCore.kt")
        assertTrue(g.contains("minSpacing = 0.sp, short = short, shortest = shortest"))
        assertEquals(Triple("GBA", 13f, 2f), trackedFit(listOf("GAMES · GAME BOY ADVANCE", "GAME BOY ADVANCE", "GBA"), 13f, 10f, 2f, 0f) { l, _, _ -> l.length <= 3 })
    }
}
