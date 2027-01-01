package com.shelf.launcher.device

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Update 927 (D992): at the 80 % limit the charger's input was cut off, Android said "not plugged", the stop was let go, the charger
 * came back as a fresh plug-in and was cut off again - every 1-2 s, and each of these lights the screen, lid closed or not.
 */
class ChargeLoop927Test {
    /** A handheld on the cable whose only switch cuts the charger off: how often does Android see a cable pulled or put in? */
    private fun cableEvents(from: Int, checksPerPercent: Int, until: Int, drain: Boolean): Int {
        var paused: Boolean? = null; var draining = false; var events = 0; var online = true; var level = from * checksPerPercent
        repeat(4000) {
            val pct = level / checksPerPercent
            if (pct <= until && it > 0) return events
            if (drain) draining = ChargeLimiter.wantDrain(true, online, draining, pct)
            else paused = ChargeLimiter.wantPause(true, online, inputHeld = paused == true, percent = pct, stopAt = 80, paused = paused)
            val off = draining || paused == true
            if (off == online) { online = !off; events++ }
            level += if (online) 1 else -1
        }
        return events
    }

    @Test fun atTheLimitTheChargerIsCutOffOnceAndNotAgain() =
        assertEquals("one cut-off at 80 %, one charge again under 77 %", 1, cableEvents(from = 79, checksPerPercent = 20, until = 77, drain = false))

    @Test fun theWayDownFromAboveIsOneCutToo() =
        assertEquals(1, cableEvents(from = 95, checksPerPercent = 20, until = 82, drain = true))

    @Test fun itHoldsUntilTheResumePointAndThenCharges() {
        fun held(pct: Int) = ChargeLimiter.wantPause(true, plugged = false, inputHeld = true, percent = pct, stopAt = 80, paused = true)
        assertTrue(held(80)); assertTrue(held(79)); assertTrue(held(77)); assertFalse(held(76))
        assertTrue(ChargeLimiter.wantDrain(true, plugged = false, draining = true, percent = 82))
        assertFalse(ChargeLimiter.wantDrain(true, plugged = false, draining = true, percent = 81))
    }

    @Test fun aRealUnplugAndTheSwitchOffStillLetGo() {
        assertFalse(ChargeLimiter.wantPause(true, plugged = false, inputHeld = false, percent = 80, stopAt = 80, paused = true))
        assertFalse(ChargeLimiter.wantPause(false, plugged = false, inputHeld = true, percent = 90, stopAt = 80, paused = true))
        assertFalse(ChargeLimiter.wantDrain(true, plugged = false, draining = false, percent = 95))
        assertFalse(ChargeLimiter.wantDrain(false, plugged = true, draining = true, percent = 95))
    }

    @Test fun onTheCableNothingChanged() {
        fun want(pct: Int, paused: Boolean?) = ChargeLimiter.wantPause(true, plugged = true, inputHeld = false, percent = pct, stopAt = 80, paused = paused)
        assertTrue(want(80, false)); assertFalse(want(78, false)); assertTrue(want(78, true)); assertFalse(want(76, true)); assertFalse(want(78, null))
    }

    @Test fun theSwitchThatLeavesTheChargerOnlineComesFirst() {
        val b = "/sys/class/power_supply/battery/"
        assertEquals(listOf("r", b + "battery_charging_enabled", b + "input_suspend", b + "charge_control_limit"),
            ChargeLimiter.quietFirst(listOf("r", b + "input_suspend", b + "charge_control_limit", b + "battery_charging_enabled")))
        val without = listOf("r", b + "input_suspend", b + "charge_control_limit")
        assertEquals("nothing to choose from: as it was", without, ChargeLimiter.quietFirst(without))
    }
}
