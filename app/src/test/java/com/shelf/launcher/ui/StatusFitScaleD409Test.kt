package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Test

/** 795 (D409, KONKR Bubbles crowded x1.3): a cluster that doesn't fit even at its most compact level is drawn smaller, never off-screen. */
internal class StatusFitScaleD409Test {
    @Test fun fitsUnscaled() { assertEquals(1f, statusFitScale(250, 267), 0f); assertEquals(1f, statusFitScale(267, 267), 0f) }
    @Test fun theDeviceCaseIsScaledToTheRoom() = assertEquals(267f / 298f, statusFitScale(298, 267), 0.0001f) // was placed 31 px past the edge
    @Test fun neverBelowSixtyPercent() = assertEquals(0.6f, statusFitScale(1000, 100), 0f)
    @Test fun unboundedRoomIsUnscaled() = assertEquals(1f, statusFitScale(500, androidx.compose.ui.unit.Constraints.Infinity), 0f)
}
