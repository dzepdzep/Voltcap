package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 800 (D441, S2 RP Classic 1 Dec on ca32d9a: the QA app crashed on the Pocket camera pages - 'Cannot coerce value to an empty
 * range: maximum 0 is less than minimum 1' in cameraMeterCells - when the meter had room for one cell and Tetris was 4 / 10).
 * On ca32d9a cameraMeterCells(4, 10, 1) throws; now no input throws and a lone cell never reads as complete for a partial game.
 */
internal class CameraMeterD441Test {
    @Test fun oneCellMeterDoesNotThrow() {
        assertEquals("partial: the single cell stays dark", 0, cameraMeterCells(4, 10, 1))
        assertEquals(0, cameraMeterCells(1, 140, 1))
        assertEquals(0, cameraMeterCells(139, 140, 1))
        assertEquals("complete: lit", 1, cameraMeterCells(10, 10, 1))
        assertEquals(0, cameraMeterCells(0, 10, 1))
    }

    @Test fun noInputThrowsAndTheMeterNeverLies() {
        for (cells in -2..12) for (total in -1..15) for (earned in -2..17) {
            val lit = cameraMeterCells(earned, total, cells)
            assertTrue("$earned/$total in $cells cells -> $lit", lit in 0..maxOf(0, cells))
            if (total > 0 && cells > 0) {
                val e = earned.coerceIn(0, total)
                if (e == total) assertEquals(cells, lit)
                else assertTrue("partial never full: $earned/$total $cells", lit < cells)
                if (e in 1 until total && cells >= 2) assertTrue("one earned shows: $earned/$total $cells", lit >= 1)
            }
        }
    }

    @Test fun cellCountIsZeroWhenNotEvenOneFits() {
        assertEquals(0, cameraMeterCellCount(0f, 3f))
        assertEquals(0, cameraMeterCellCount(5f, 3f))   // a cell is 2 units (6 px): no room
        assertEquals(1, cameraMeterCellCount(6f, 3f))
        assertEquals(1, cameraMeterCellCount(14f, 3f))
        assertEquals(2, cameraMeterCellCount(15f, 3f))  // 2 + 1 + 2 units
        assertEquals(10, cameraMeterCellCount(87f, 3f))
        assertEquals(0, cameraMeterCellCount(30f, 0f))
        for (w in 0..200) { val n = cameraMeterCellCount(w.toFloat(), 3f); assertTrue("cells fit $w px", n == 0 || (n * 3 - 1) * 3 <= w) }
    }
}
