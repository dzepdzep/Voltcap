package com.shelf.launcher.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 808: the R0 findings of the 806 hardware re-run (D446 - D450), pure parts and source pins. */
class Fixes808Test {
    private fun src(name: String): String = (File("src/main/java/com/shelf/launcher/ui/$name").takeIf { it.exists() }
        ?: File("app/src/main/java/com/shelf/launcher/ui/$name")).readText()

    @Test fun nightPanelEndsAtAWholeFactRow_D447() {
        assertEquals(300, nightSnapViewport(300, listOf(60, 120, 180, 240))) // everything fits: the room as it is
        assertEquals(300, nightSnapViewport(300, emptyList())) // not measured yet
        assertEquals(240, nightSnapViewport(300, listOf(60, 120, 180, 240, 330))) // MAKER's row would cross the edge: end before it
        assertEquals(300, nightSnapViewport(300, listOf(100, 400))) // whole rows would leave under half: the room as it is
        assertEquals(300, nightSnapViewport(300, listOf(320))) // not one whole row fits: the room as it is
        val s = src("WinScenes.kt")
        assertTrue(s.contains("nightSnapViewport(c.maxHeight, statEnds.values.toList())"))
        assertTrue(s.contains("statEnds[idx] = (lc.positionInParent().y + lc.size.height).toInt()"))
    }

    @Test fun storageStatusLineGivesWayUnlessUrgent_D448() {
        assertTrue(storageStatusGivesWay(listOf(false))) // "Save sync is not set up": one press away (SAVE SYNC)
        assertFalse(storageStatusGivesWay(listOf(false, true))) // a save problem keeps its place
        assertFalse(storageStatusGivesWay(emptyList()))
        assertTrue(src("WinScenes.kt").contains(
            "if (storageStatusGivesWay(ctx.chips.map { it.urgent })) WholeRows(Modifier.fillMaxWidth()) { StorageStatusLine(ctx, live) }"))
    }

    @Test fun statusBarTouchTargetsAreAtLeast24dp_D450() {
        assertEquals(24.dp, STATUS_TOUCH_MIN)
        assertTrue(src("AccessoryStatus.kt").contains("heightIn(min = STATUS_TOUCH_MIN).widthIn(min = STATUS_TOUCH_MIN)"))
        val hc = src("HomeChrome.kt")
        assertTrue(hc.contains("Box(Modifier.heightIn(min = STATUS_TOUCH_MIN).tapOnly(onSearchButtonClick)"))
        assertTrue(hc.contains("heightIn(min = STATUS_TOUCH_MIN)"))
    }

    @Test fun arcadeFacesAreMarkedTiltedForTheQaDump_D449() {
        assertTrue(src("ArcadeCabinets.kt").contains("Modifier.semantics { this[QaClip.Tilted] = true }"))
        assertTrue(src("QaClip.kt").contains("if (tilted(n)) sb.append(\"\\\"tilt\\\":true,\")"))
    }

    @Test fun greenCoreHeaderTracksBeforeItSlides_D446() {
        assertTrue(src("StyleGreenCore.kt").contains("minSpacing = 0.sp, short = short"))
    }
}
