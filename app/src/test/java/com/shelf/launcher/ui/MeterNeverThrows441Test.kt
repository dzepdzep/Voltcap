package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 801 (D441 - S1 / S2 re-run 2, RP Classic, QA build ca32d9a): the Pocket camera page crashed the QA app -
 * "Cannot coerce value to an empty range: maximum 0 is less than minimum 1" in cameraMeterCells, a one-cell meter (the ORDER
 * key took the meter's room) and a partly earned game (Tetris 4 / 10). Seven sibling meters had the same `coerceIn(1, n - 1)`.
 * 800 fixed Camera; 801 puts every achievement meter through one rule, nativeMeterLit - this sweeps them all over small, odd
 * and extreme inputs. Fails on ca32d9a (cameraMeterCells(4, 10, 1) threw; Int overflow in the others past ~200 M achievements).
 */
class MeterNeverThrows441Test {
    private val meters: List<Pair<String, (Int, Int, Int) -> Int>> = listOf(
        "camera" to ::cameraMeterCells, "core" to ::coreCharge, "disc" to ::discLevel, "gallery" to ::galleryHung,
        "panels" to ::panelMeterLit, "shop" to ::shopPunched, "pocket" to { e, t, n -> pocketBlocks(e, t, n) },
        "memcard" to { e, t, n -> mcBlocks(e, t, n).second }, "shared" to { e, t, n -> nativeMeterLit(e, t, n) },
        "shared-up" to { e, t, n -> nativeMeterLit(e, t, n, MeterRound.UP) },
        "shared-nearest" to { e, t, n -> nativeMeterLit(e, t, n, MeterRound.NEAREST) },
    )

    @Test fun theDeviceCaseNoLongerThrows() {
        assertEquals(0, cameraMeterCells(4, 10, 1)) // the RP Classic crash: one cell, Tetris 4 / 10
        assertEquals(1, cameraMeterCells(10, 10, 1)) // a one-cell meter lights only when everything is earned
        assertEquals(0, cameraMeterCells(0, 10, 1))
    }

    @Test fun everyMeterIsTotalAndKeepsItsPromises() {
        for ((name, f) in meters) for (cells in -2..13) for (total in -3..31) for (earned in -4..36) {
            val lit = try { f(earned, total, cells) } catch (t: Throwable) { throw AssertionError("$name($earned, $total, $cells) threw $t") }
            val c = if (name == "memcard" && total in 1..cells) total else cells // mcBlocks draws one block per achievement up to max
            val where = "$name($earned, $total, $cells) = $lit"
            assertTrue(where, lit >= 0)
            if (total <= 0 || cells <= 0 || earned <= 0) { assertEquals(where, 0, lit); continue }
            assertTrue(where, lit <= c)
            if (earned >= total) assertEquals(where, c, lit)
            else {
                assertTrue("$where - a part never fills the meter", lit < c)
                if (c >= 2) assertTrue("$where - any progress lights one", lit >= 1)
            }
        }
    }

    @Test fun extremeNumbersNeverOverflow() {
        val big = Int.MAX_VALUE
        for ((name, f) in meters) {
            assertEquals(name, 0, f(0, big, 10)); assertEquals(name, 10, f(big, big, 10).let { if (name == "memcard") it else it })
            val half = f(big / 2, big, 10)
            assertTrue("$name half = $half", half in 1..9)
            assertTrue(name, f(big - 1, big, 10) in 1..9)
            assertEquals(name, 0, f(Int.MIN_VALUE, 10, 10)); assertEquals(name, 0, f(5, Int.MIN_VALUE, 10)); assertEquals(name, 0, f(5, 10, Int.MIN_VALUE))
        }
    }

    @Test fun roundingIsUnchangedForTheMetersThatHadIt() {
        assertEquals(5, pocketBlocks(6, 12)); assertEquals(1, pocketBlocks(1, 200)); assertEquals(9, pocketBlocks(199, 200)) // nearest
        assertEquals(3, pocketBlocks(1, 4)) // 2.5 -> 3 as Math.round did
        assertEquals(40 to 1, mcBlocks(1, 120)); assertEquals(40 to 39, mcBlocks(119, 120)) // rounded up
        assertEquals(0 to 0, mcBlocks(3, 5, 0)); assertEquals(0 to 0, mcBlocks(3, 5, -1)); assertEquals(1 to 0, mcBlocks(1, 5, 1))
    }

    @Test fun theCameraMeterDrawsOnlyWholeCellsInItsRoom() {
        assertEquals(0, cameraMeterCellCount(0f, 3f)) // the key took the room: no cell, nothing drawn
        assertEquals(0, cameraMeterCellCount(5.9f, 3f)); assertEquals(1, cameraMeterCellCount(6f, 3f)); assertEquals(3, cameraMeterCellCount(24f, 3f))
        assertEquals(0, cameraMeterCellCount(-10f, 3f)); assertEquals(0, cameraMeterCellCount(Float.NaN, 3f)); assertEquals(0, cameraMeterCellCount(30f, 0f))
        for (w in 0..400) for (px in listOf(1f, 2.5f, 3f, 4.2f)) {
            val n = cameraMeterCellCount(w.toFloat(), px)
            assertTrue("w=$w px=$px n=$n", n == 0 || (n - 1) * px * 3 + px * 2 <= w + 0.001f) // the last cell ends inside the canvas
            cameraMeterCells(4, 10, n) // never throws at any width
        }
    }
}
