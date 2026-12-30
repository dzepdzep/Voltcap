package com.shelf.launcher.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 896: Night's two tags - whether console, time and trophies fit whole beside each other at the smallest size (else the trophies alone). */
class NightTag896Test {
    @Test fun fitsAtTheSmallestSize() {
        // room 300: 300 - 4 - 72 = 224 dp for the texts, which are measured at 13 sp and may shrink to 10
        assertTrue(nightTagsFit(224.dp, 300.dp)); assertTrue(nightTagsFit(290.dp, 300.dp)); assertFalse(nightTagsFit(292.dp, 300.dp))
        assertFalse(nightTagsFit(1.dp, 60.dp))
    }
}
