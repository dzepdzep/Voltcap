package com.shelf.launcher.device.tune

/**
 * 779 (AutoTDP / Heat Guard safety audit, owner 30 Nov: "keep tuning changes separate, require evidence"): what the tuner does
 * when it cannot read the chip's temperature while it relies on it. Pure - tested with synthetic traces (TuneFailSafe779Test);
 * not measured on hardware.
 */
object TuneFailSafe {
    /**
     * Fan: with "Fan curve" / "Hold temp" Voltcap switches the fan to its manual mode and sets its speed every tick from the
     * temperature. Before 779 a tick without a reading wrote nothing, so the fan stayed at its last speed (as low as the
     * curve's 25 % from a cool menu) for as long as the readings were gone, with the vendor's own fan curve switched off.
     * After [FAN_GRACE_MS] without a reading the fan is held at [FAN_SAFE_PERCENT] or more until readings return.
     */
    /**
     * 0.7.1 (owner, 3 Dec): the fan behaves exactly as in 0.7.0 - the 779 fan fail-safe and the manual-fan release on service stop
     * are OFF until HW-36 (real fan, owner's separate approval) passes. Flip to true only with that evidence.
     */
    const val FAN_CHANGES_ENABLED = false
    const val FAN_GRACE_MS = 6_000L
    const val FAN_SAFE_PERCENT = 80

    /** The fan speed to write now: null within the grace (keep what is set), else at least [FAN_SAFE_PERCENT]. Pure. */
    fun fanPercent(lastPercent: Int?, missingMs: Long): Int? =
        if (missingMs < FAN_GRACE_MS) null else maxOf(lastPercent ?: 0, FAN_SAFE_PERCENT).coerceAtMost(100)

    /**
     * Heat guard: it can only act on a reading. Before 779 a guard with no readings said "Now: not restricting", which reads
     * as "checked and cool". After [HEAT_BLIND_MS] without one while a game runs it says it cannot read the temperature
     * (the handheld's own thermal protection still applies); any step it already holds stays (the safe direction).
     */
    const val HEAT_BLIND_MS = 10_000L

    fun heatBlind(missingMs: Long): Boolean = missingMs >= HEAT_BLIND_MS
}
