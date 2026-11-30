package com.shelf.launcher.ui

import androidx.compose.runtime.mutableStateOf

/**
 * 778 PROTOTYPE (owner 29 Nov: "build an isolated geometry prototype ... Do not alter the production cartridge geometry until
 * I've reviewed the comparisons. Clearly mark any dimensions that are estimated"). QA / tests ONLY: [on] is never a setting and
 * nothing in the app sets it - off (always, in the app) the cartridges are drawn exactly as before, pixel for pixel.
 *
 * Proposed: the Game Boy family paks are not one even slab - each is thinner where it goes into the console (the back steps in
 * above the contacts), and the GBA's top is thicker than the 8 mm the production model uses for the whole pak. docs/claude/
 * GB_GEOMETRY_PROTO_778.md has every number with its source and whether it is measured or estimated.
 */
internal object CartProto {
    /**
     * 779 (owner: "Do not alter all Game Boy-family cartridges based on one unverified geometry assumption"): the models the
     * prototype draws stepped, one by one - empty (always, in the app): every pak as before.
     */
    val models = mutableStateOf<Set<String>>(emptySet())
    /**
     * 780 (owner: "Prototype the front-face correction next: arched recess, embossed / shaped GAME BOY ADVANCE area, front-face
     * detailing that better matches real cartridges"): the models whose front face is drawn the prototype's way. Empty (always,
     * in the app): the production face. Separate from [models], so the face and the thickness are reviewed on their own.
     */
    val fronts = mutableStateOf<Set<String>>(emptySet())
    fun frontOn(id: String): Boolean = id in fronts.value

    /** Every model with a proposed step on (comparison sheets). */
    fun all() { models.value = STEPS.keys }
    fun off() { models.value = emptySet(); fronts.value = emptySet() }

    /**
     * A pak whose back steps in: [fullT] mm thick above [thinFrom] mm (from the top of its face), [thinT] mm below it (the step
     * on its back). [measured]: which of the numbers come from a source (the rest are ESTIMATED).
     */
    class Step(val fullT: Float, val thinT: Float, val thinFrom: Float, val measured: String, val estimated: String,
        /** 779: where the two shell halves meet, mm from the front face. */
        val seamFromFront: Float = SlabSide.FRONT_HALF)

    val STEPS: Map<String, Step> = mapOf(
        "gba" to Step(fullT = 9f, thinT = 6f, thinFrom = 22.5f,
            measured = "9 mm (ConsoleMods 60 x 35 x 9; Wikipedia's upper bound); 6 mm (Wikipedia's lower bound; GameRascal ~6; iFixit 0.25 in); " +
                "the step on the back at 22.5 mm (CartBacks' rear photo, update 466; 779: the opened back shell in JWolfie98's CC BY-SA 4.0 " +
                "photo reads 23.3 mm)",
            estimated = "the seam 3.5 mm from the front (the side groove in the PD three-quarter photo, by eye)",
            seamFromFront = 3.5f),
        "gb" to Step(fullT = 7.8f, thinT = 6.6f, thinFrom = 54.5f,
            measured = "7.8 mm (ConsoleMods; update 468 side photos)",
            estimated = "6.6 mm below the step (7.8 minus the 1.2 mm of back shell behind the board - SlabSide, update 469) and its line at 54.5 mm (CartBacks)"),
        "gbc_dual" to Step(fullT = 7.8f, thinT = 6.6f, thinFrom = 55f,
            measured = "7.8 mm (the Game Boy mould - Game Verifying, update 300)",
            estimated = "as gb: 6.6 mm below the step at 55 mm (CartBacks)"),
        "gbc" to Step(fullT = 7.8f, thinT = 6.6f, thinFrom = 55f,
            measured = "7.8 mm body (update 468: the CC BY-SA side photos, scaled by the 58 mm width). ConsoleMods' 9 mm matches the " +
                "maximum over the top grip ridge, not the body - the same site gives 9 mm for the DMG pak too (779: see the doc)",
            estimated = "as gb: 6.6 mm below the step at 55 mm (CartBacks); that ConsoleMods' 9 is the grip's maximum (a hypothesis)")
    )

    fun step(sh: CartShell?): Step? = if (sh != null && sh.id in models.value) STEPS[sh.id] else null

    /** The piece's depth (thickness / longest side) - the prototype's full thickness where it has one, else the shell's. */
    fun depth(sh: CartShell): Float = ((step(sh)?.fullT ?: sh.t) / maxOf(sh.w, sh.h)).coerceIn(0.02f, 0.4f)

    /** The step as the renderer uses it: share of the face's height that keeps the full thickness, and thin / full. Pure. */
    fun geom(sh: CartShell): StepGeom? = step(sh)?.let { StepGeom(it.thinFrom / sh.h, it.thinT / it.fullT) }
}

/** 778: [fullTo] the share of the face (from its top) with the full thickness; [thin] the thinner part's thickness / the full. */
internal class StepGeom(val fullTo: Float, val thin: Float)
