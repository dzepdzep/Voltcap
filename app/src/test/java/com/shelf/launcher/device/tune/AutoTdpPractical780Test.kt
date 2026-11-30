package com.shelf.launcher.device.tune

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * 780 (owner, after Batch 779: "a practical audit focused on real-world behaviour, not just safety ... identify combinations that
 * are technically safe but practically too aggressive ... check whether games can get starved too easily ... how this interacts
 * with Heat Guard"). CLOUD, SIMULATED: TuneSim with dense Snapdragon 8 Gen 2-class tables (ESTIMATED, TuneSim.denseTables), the
 * real Tuner.compute and the real AutoTdpController, against MODELLED games - each a share of the big / prime cores and the GPU it
 * needs for its frame cap, and a whole-handheld power draw that grows with the work done. The game numbers are assumptions (named
 * below), not measurements; what is measured is what the real code does with them.
 *
 * Writes build/autotdp780/ (matrix.md, loop.md, loop.json). Asserts only what must always hold; findings are reported, not hidden.
 */
@RunWith(RobolectricTestRunner::class)
class AutoTdpPractical780Test {
    private lateinit var ctx: Context

    @Before fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences("tuner", Context.MODE_PRIVATE).edit().clear().commit()
        assertTrue(TuneSim.set(true, isolatedQa = true))
        TuneSim.denseTables()
        Tuner.resetSupported()
    }

    @After fun tearDown() {
        runCatching { Tuner.onGameEnded(ctx) }
        TuneSim.set(false, isolatedQa = true)
        Tuner.resetSupported()
    }

    /** A modelled game: the share of each part's top speed it needs to hold [capFps] (ASSUMED), and its frame cap. */
    data class GameModel(val name: String, val cpu: Float, val gpu: Float, val capFps: Int)

    private val games = listOf(
        GameModel("2D / GBA", 0.20f, 0.10f, 60),
        GameModel("PS1 / N64", 0.35f, 0.30f, 60),
        GameModel("PS2 / GameCube", 0.70f, 0.55f, 60),
        GameModel("Switch (heavy, 30 fps)", 0.90f, 0.85f, 30),
        GameModel("PS2 at the edge", 0.92f, 0.70f, 60)
    )

    private class Parts(val little: Float, val big: Float, val prime: Float, val gpu: Float)

    private fun parts(t: Tuner.Target): Parts {
        val cs = TuneHardware.clusters(); val g = TuneHardware.gpu()!!
        fun f(i: Int) = (t.max[cs[i].policy] ?: cs[i].maxKhz).toFloat() / cs[i].maxKhz
        val gm = g.levelMhz[(t.gpuMax ?: 0).coerceIn(0, g.slowest)].toFloat() / g.levelMhz[0]
        return Parts(f(0), f(1), f(2), gm)
    }

    /** Emulators lean on one or two fast threads: the CPU share is mostly the prime and big cores. */
    private fun cpuShare(p: Parts) = 0.55f * p.prime + 0.45f * p.big

    private fun fpsOf(g: GameModel, p: Parts): Float = g.capFps * minOf(1f, cpuShare(p) / g.cpu, p.gpu / g.gpu)

    /** Whole-handheld battery draw, W (ASSUMED model): screen / radios 2.5 W + the work actually done. */
    private fun wattsOf(g: GameModel, p: Parts): Float {
        val cw = minOf(cpuShare(p), g.cpu); val gw = minOf(p.gpu, g.gpu)
        return 2.5f + 7f * cw.pow(1.5f) + 5f * gw.pow(1.5f)
    }

    // ---------------- static matrix ----------------

    @Test fun effectiveCapsMatrix() {
        val tiers = listOf(PowerTier.OFF, PowerTier.MAX, PowerTier.BALANCED, PowerTier.SAVER, PowerTier.ECO, PowerTier.CUSTOM)
        val sb = StringBuilder("| Tier | Target | AutoTDP level | Underclock | Big % | Prime % | GPU % | CPU share % | Flag |\n|---|---|---|---|---|---|---|---|---|\n")
        val problems = mutableListOf<String>()
        var flagged = 0
        for (tier in tiers) for (target in listOf(100, 70, 50)) for (lvl in listOf(1f, 0.7f, 0.5f, AutoTdpController.MIN_LEVEL))
            for (uc in listOf(Underclock.AUTO, Underclock.HEAVY)) {
                val p = TuneProfile(tier = tier, powerTarget = target, autoTdp = true, underclock = uc,
                    clusterCaps = if (tier == PowerTier.CUSTOM) mapOf("Little" to 90, "Big" to 85, "Prime" to 80) else emptyMap(), gpuCap = 80)
                val t = Tuner.compute(p, lvl)
                val q = parts(t)
                val share = cpuShare(q)
                // "Practically too aggressive": a full-speed tier (Stock / Max / Custom >= 80) left with under 40 % of the fast cores'
                // speed - a PS2-class game (needs ~70 %) can't hold its frame rate there, whatever AutoTDP wants.
                val fullTier = tier == PowerTier.OFF || tier == PowerTier.MAX || tier == PowerTier.CUSTOM
                val flag = when {
                    fullTier && share < 0.40f -> "TOO LOW for a full-speed tier"
                    share < 0.25f -> "floor: 2D only"
                    else -> ""
                }
                if (flag.isNotEmpty()) flagged++
                if (q.big > 1.001f || q.prime > 1.001f || q.gpu > 1.001f) problems += "$tier $target $lvl $uc: over 100 %"
                sb.append("| ${tier.label} | $target % | ${"%.2f".format(lvl)} | ${uc.label} | ${pct(q.big)} | ${pct(q.prime)} | ${pct(q.gpu)} | ${pct(share)} | $flag |\n")
            }
        // Heat guard on top: the deepest cut of each preset, on Max at full level and at the AutoTDP floor.
        sb.append("\n### Heat guard on top (Max, target 100 %, underclock With power)\n\n| Preset | Cut % | Level | Big % | Prime % | GPU % |\n|---|---|---|---|---|---|\n")
        for (preset in HeatGuardPreset.values()) {
            val cut = heatAt(preset)
            for (lvl in listOf(1f, AutoTdpController.MIN_LEVEL)) {
                val q = parts(Tuner.compute(TuneProfile(tier = PowerTier.MAX, autoTdp = true), lvl))
                sb.append("| ${preset.label} | $cut | ${"%.2f".format(lvl)} | ${pct(q.big)} | ${pct(q.prime)} | ${pct(q.gpu)} |\n")
            }
            runCatching { Tuner.onGameEnded(ctx) }
        }
        write("matrix.md", "# Effective caps - SIMULATED dense SD8G2-class tables (ESTIMATED), real Tuner.compute\n\n$flagged flagged rows.\n\n$sb")
        println("AUTOTDP780 matrix rows flagged=$flagged problems=${problems.size}")
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** Runs a hot game until the heat guard reaches [preset]'s deepest step; returns the cut, %. */
    private fun heatAt(preset: HeatGuardPreset): Int {
        val store = TuneStore(ctx)
        store.heatGuard = true; store.heatGuardPreset = preset; store.heatGuardC = 85
        store.setForKey("com.example.hot", TuneProfile(tier = PowerTier.MAX, autoTdp = true))
        Tuner.onGameLaunch(ctx, "com.example.hot", "Hot", "com.example.hot")
        repeat(900) { Tuner.heatTick(97f, 1_000L) }
        return Tuner.status.value.heatCut
    }

    // ---------------- closed loop ----------------

    data class Run(
        val profile: String, val game: String, val power: String, val target: Int?, val endLevel: Float, val fpsPct: Int,
        val belowPct: Int, val recoverTicks: Int, val reachable: Boolean, val verdict: String
    )

    /**
     * One game session, the way TuneService runs it each second: the real controller's tick sets Tuner's level (Tuner.setLevel, which
     * also refuses raises a ceiling makes useless), then AutoTDP's own underclock steps (Tuner.autoUnderclockTick) from the same
     * readings plus the modelled CPU / GPU busy %; the game then runs at whatever Tuner.compute gives for the live level and step.
     */
    private var runNo = 0
    private fun simulate(name: String, prof: TuneProfile, g: GameModel, onBattery: Boolean, fixedTarget: Int = 0): Run {
        runCatching { Tuner.onGameEnded(ctx) }
        ctx.getSharedPreferences("tuner", Context.MODE_PRIVATE).edit().clear().commit()
        val key = "com.example.game${runNo++}"
        val p = prof.copy(targetFps = fixedTarget)
        TuneStore(ctx).setForKey(key, p)
        Tuner.onGameLaunch(ctx, key, g.name, key)
        val ctl = AutoTdpController(p.autoMode, p.targetFps)
        val reachable = fpsOf(g, parts(Tuner.compute(p.copy(underclock = if (p.underclock == Underclock.AUTO) Underclock.OFF else p.underclock), 1f))) >= g.capFps * 0.98f
        var game = g
        val fpsLog = ArrayList<Float>(); var recover = -1
        for (tick in 1..600) {
            if (tick == 300) game = g.copy(cpu = minOf(0.98f, g.cpu * 1.35f), gpu = minOf(0.98f, g.gpu * 1.35f)) // a heavier scene
            val q = parts(Tuner.compute(Tuner.currentProfile(), Tuner.autoTdpLevel()))
            val fps = fpsOf(game, q)
            fpsLog += fps
            if (tick > 300 && recover < 0 && fps >= game.capFps * 0.95f) recover = tick - 300
            val w = wattsOf(game, q)
            val input = TdpInput(fps = fps, fresh = true, displayCounter = false, batteryW = if (onBattery) w else null, screenHz = 60f)
            Tuner.setLevel(ctl.tick(Tuner.autoTdpLevel(), input))
            val ratio = fps / game.capFps
            val cpuBusy = (game.cpu * ratio / cpuShare(q).coerceAtLeast(0.01f) * 100).roundToInt().coerceIn(0, 100)
            val gpuBusy = (game.gpu * ratio / q.gpu.coerceAtLeast(0.01f) * 100).roundToInt().coerceIn(0, 100)
            Tuner.autoUnderclockTick(fps, ctl.underclockTarget, cpuBusy, gpuBusy, ctl.state == TdpState.POWER_LIMITED || (ctl.smoothedW ?: 0f) > p.autoMode.ceilingW, 1_000L)
        }
        val endLevel = Tuner.autoTdpLevel()
        val uc = Tuner.status.value.autoUnderclock?.label ?: Tuner.currentProfile().effectiveUnderclock.label
        val tail = fpsLog.subList(200, 300) // the steady part before the scene change
        val fpsPct = (tail.average() / g.capFps * 100).roundToInt()
        val below = (fpsLog.subList(60, 600).count { it < g.capFps * 0.9f } * 100f / 540).roundToInt()
        val verdict = when {
            !reachable -> "profile-limited (can't reach ${g.capFps} even at full level)"
            fpsPct < 90 && !onBattery -> "STARVED by AutoTDP"
            fpsPct < 90 -> "budget-limited (${p.autoMode.label} ${p.autoMode.ceilingW.toInt()} W)"
            recover < 0 -> "heavier scene not reached (budget or caps)"
            recover > 8 -> "slow recovery"
            else -> "ok"
        }
        return Run(name, g.name, if (onBattery) "battery" else "charger", ctl.target, endLevel, fpsPct, below, recover, reachable, "$verdict [uc $uc]")
    }

    /**
     * 781 (owner: "verify 30 FPS games on 60/120 Hz displays, 60 FPS games initially running around 45 FPS, fixed target versus
     * automatic detection, learned starting levels, Efficient / Balanced / Smooth, charging versus battery, power-budget and Heat
     * Guard restrictions, FPS sensor loss and unreliable readings, switching games and returning from Recents"). One session per
     * case, driven as TuneService drives it; each case reports the target found and the frame rate held, and what limited it -
     * a false target (FALSE TARGET) is told apart from an intentional limit (budget / heat / the profile's own caps).
     */
    data class Case(val name: String, val prof: TuneProfile, val g: GameModel, val hz: Float = 60f, val fixed: Int = 0, val learned: Float? = null,
        val battery: (Int) -> Boolean = { false }, val hot: (Int) -> Boolean = { false }, val noFps: (Int) -> Boolean = { false },
        val panel: Boolean = false, val ticks: Int = 400, val expectTarget: Int?)

    private fun session(c: Case): Triple<Int?, Int, String> {
        runCatching { Tuner.onGameEnded(ctx) }
        ctx.getSharedPreferences("tuner", Context.MODE_PRIVATE).edit().clear().commit()
        val key = "com.example.case${runNo++}"
        val p = c.prof.copy(targetFps = c.fixed)
        val store = TuneStore(ctx)
        store.setForKey(key, p)
        store.heatGuard = true; store.heatGuardPreset = HeatGuardPreset.AGGRESSIVE; store.heatGuardC = 85
        c.learned?.let { store.setLearnedLevel(key, it) }
        Tuner.onGameLaunch(ctx, key, c.g.name, key)
        val startLevel = Tuner.autoTdpLevel()
        val ctl = AutoTdpController(p.autoMode, p.targetFps)
        val tail = ArrayList<Float>()
        for (tick in 1..c.ticks) {
            Tuner.heatTick(if (c.hot(tick)) 97f else 60f, 1_000L)
            val q = parts(Tuner.compute(Tuner.currentProfile(), Tuner.autoTdpLevel()))
            val fps = minOf(fpsOf(c.g, q), c.hz)
            if (tick > c.ticks - 60) tail += fps
            val w = wattsOf(c.g, q)
            val live = Tuner.status.value
            val input = TdpInput(fps = if (c.noFps(tick)) null else fps, fresh = true, displayCounter = c.panel,
                batteryW = if (c.battery(tick)) w else null, screenHz = c.hz, restricted = live.heatCut > 0 || live.vendorThrottle)
            Tuner.setLevel(ctl.tick(Tuner.autoTdpLevel(), input))
            val ratio = fps / c.g.capFps
            val cpuBusy = (c.g.cpu * ratio / cpuShare(q).coerceAtLeast(0.01f) * 100).roundToInt().coerceIn(0, 100)
            val gpuBusy = (c.g.gpu * ratio / q.gpu.coerceAtLeast(0.01f) * 100).roundToInt().coerceIn(0, 100)
            Tuner.autoUnderclockTick(if (c.noFps(tick)) null else fps, ctl.underclockTarget, cpuBusy, gpuBusy,
                ctl.state == TdpState.POWER_LIMITED || ctl.budgetOver, 1_000L)
        }
        val pct = (tail.average() / minOf(c.g.capFps.toFloat(), c.hz) * 100).roundToInt()
        return Triple(ctl.target, pct, "start level ${"%.2f".format(startLevel)}, end ${"%.2f".format(Tuner.autoTdpLevel())}")
    }

    @Test fun targetFixVerification() {
        val bal = TuneProfile(tier = PowerTier.MAX, autoTdp = true)
        val g30 = GameModel("30 fps game", 0.55f, 0.50f, 30)
        val g60 = GameModel("PS2-class at the edge", 0.92f, 0.70f, 60) // ~45-52 fps at the start level, 60 at full clocks
        val cases = listOf(
            Case("30 fps game, 60 Hz", bal, g30, 60f, expectTarget = 30),
            Case("30 fps game, 120 Hz", bal, g30, 120f, expectTarget = 30),
            Case("60 fps game starting near 45", bal, g60, expectTarget = 60),
            Case("same, fixed target 60", bal, g60, fixed = 60, expectTarget = 60),
            Case("same, learned start 0.35", bal, g60, learned = 0.35f, expectTarget = 60),
            Case("same, Efficient", bal.copy(autoMode = AutoTdpMode.EFFICIENT), g60, expectTarget = 60),
            Case("same, Smooth", bal.copy(autoMode = AutoTdpMode.SMOOTH), g60, expectTarget = 60),
            Case("same, on battery (Efficient budget) the whole time", bal.copy(autoMode = AutoTdpMode.EFFICIENT), g60, battery = { true }, expectTarget = null),
            Case("battery for 120 s, then the charger", bal.copy(autoMode = AutoTdpMode.EFFICIENT), g60, battery = { it <= 120 }, expectTarget = 60),
            Case("hot at the start (heat guard cutting), then cool", bal, g60, hot = { it <= 150 }, ticks = 600, expectTarget = 60),
            Case("frame-rate reading lost 20 s mid-session", bal, g60, noFps = { it in 200..219 }, expectTarget = 60),
            Case("no frame-rate reading at all", bal, g60, noFps = { true }, expectTarget = null),
            Case("panel counter (unverified) on a 60 Hz panel", bal, g60, panel = true, expectTarget = 60)
        )
        val sb = StringBuilder("| Case | Target found | fps % of cap (last 60 s) | Levels | Expected target | Result |\n|---|---|---|---|---|---|\n")
        val fails = mutableListOf<String>()
        for (c in cases) {
            val (t, pct, lv) = session(c)
            val ok = when {
                c.expectTarget == null -> true // budget / no signal: an intentional limit, reported
                else -> t == c.expectTarget
            }
            val result = when {
                !ok -> "FALSE TARGET"
                c.battery(c.ticks) -> "budget-limited (intentional)"
                c.noFps(c.ticks) -> "no signal: holds, never lowers"
                else -> "ok"
            }
            if (!ok) fails += "${c.name}: target $t, expected ${c.expectTarget}"
            sb.append("| ${c.name} | ${t ?: "-"} | $pct | $lv | ${c.expectTarget ?: "(limit)"} | $result |\n")
        }
        // switching games / back from Recents: a new session starts a fresh controller and drops a session-only change
        Tuner.onGameLaunch(ctx, "com.example.first", "First", "com.example.first")
        val s1 = Tuner.session
        Tuner.cycleAutoTdpActive(ctx)
        Tuner.libraryApps = mapOf("com.example.second" to "Second")
        assertTrue(Tuner.onForeground(ctx, "com.example.second"))
        assertTrue("a new session", Tuner.session > s1)
        assertTrue("the session-only change did not follow into the next game", !Tuner.status.value.sessionOnly)
        Tuner.libraryApps = emptyMap()
        sb.append("| Switching games / back from Recents | new session (${s1} -> ${Tuner.session}), session-only change dropped | - | - | - | ok |\n")
        write("verify781.md", "# AutoTDP target fix - verification (SIMULATED, real controller / Tuner, MODELLED games)\n\n$sb")
        println("AUTOTDP781 cases=${cases.size} falseTargets=${fails.size}")
        fails.forEach { println("AUTOTDP781   $it") }
        assertTrue(fails.joinToString("\n"), fails.isEmpty())
    }

    @Test fun closedLoop() {
        val profiles = listOf(
            "Max + AutoTDP Efficient" to TuneProfile(tier = PowerTier.MAX, autoTdp = true, autoMode = AutoTdpMode.EFFICIENT),
            "Max + AutoTDP Balanced" to TuneProfile(tier = PowerTier.MAX, autoTdp = true, autoMode = AutoTdpMode.BALANCED),
            "Max + AutoTDP Smooth" to TuneProfile(tier = PowerTier.MAX, autoTdp = true, autoMode = AutoTdpMode.SMOOTH),
            "Max 70 % + AutoTDP Balanced" to TuneProfile(tier = PowerTier.MAX, powerTarget = 70, autoTdp = true),
            "Balanced tier + AutoTDP Balanced" to TuneProfile(tier = PowerTier.BALANCED, autoTdp = true),
            "Power saving + AutoTDP Balanced" to TuneProfile(tier = PowerTier.SAVER, autoTdp = true),
            "Stock + AutoTDP Balanced" to TuneProfile(tier = PowerTier.OFF, autoTdp = true)
        )
        val runs = ArrayList<Run>()
        for ((pn, p) in profiles) for (g in games) for (bat in listOf(false, true)) runs += simulate(pn, p, g, bat)
        // detection vs a fixed target: the same profile told the game's frame rate
        val fixed = games.map { g -> simulate("Max + AutoTDP Balanced, target fixed ${g.capFps}", TuneProfile(tier = PowerTier.MAX, autoTdp = true), g, false, g.capFps) }
        val sb = StringBuilder("| Profile | Game | Power | Target found | End level | fps % of cap | ticks < 90 % | Recovery (ticks) | Verdict |\n|---|---|---|---|---|---|---|---|---|\n")
        for (r in runs + fixed) sb.append("| ${r.profile} | ${r.game} | ${r.power} | ${r.target ?: "-"} | ${"%.2f".format(r.endLevel)} | ${r.fpsPct} | ${r.belowPct} % | ${if (r.recoverTicks < 0) "-" else r.recoverTicks} | ${r.verdict} |\n")
        write("loop.md", "# AutoTDP closed loop - SIMULATED (real AutoTdpController + Tuner.compute; MODELLED games and power)\n\n$sb")
        write("loop.json", "[" + (runs + fixed).joinToString(",\n") { r ->
            "{\"profile\":\"${r.profile}\",\"game\":\"${r.game}\",\"power\":\"${r.power}\",\"target\":${r.target ?: "null"},\"level\":${"%.2f".format(r.endLevel)},\"fps\":${r.fpsPct},\"below\":${r.belowPct},\"recover\":${r.recoverTicks},\"verdict\":\"${r.verdict}\"}"
        } + "]")
        val starved = runs.filter { it.verdict.startsWith("STARVED") }
        println("AUTOTDP780 loop runs=${runs.size} starved=${starved.size} budget=${runs.count { it.verdict.startsWith("budget") }} " +
            "profileLimited=${runs.count { it.verdict.startsWith("profile") }} slow=${runs.count { it.verdict == "slow recovery" }}")
        starved.forEach { println("AUTOTDP780   STARVED ${it.profile} / ${it.game}: target ${it.target}, ${it.fpsPct} %") }
        // invariants that must hold whatever the model: the level stays in range, and a fixed target is never starved on a charger
        assertTrue((runs + fixed).all { it.endLevel in AutoTdpController.MIN_LEVEL..1f })
        assertTrue(fixed.filter { it.reachable }.joinToString { "${it.game} ${it.fpsPct}" }, fixed.filter { it.reachable }.all { it.fpsPct >= 90 })
    }

    // ---------------- what the user is told ----------------

    @Test fun theLineNamesEveryCapInForce() {
        val eco = TuneProfile(tier = PowerTier.ECO, autoTdp = true, underclock = Underclock.OFF)
        assertTrue(powerLine(eco, null, 0, TuneSource.GAME, "Doom").startsWith("Eco tier + AutoTDP Balanced"))
        // Max / Stock add no cap of their own: not named (the old wording stays)
        assertTrue(powerLine(TuneProfile(tier = PowerTier.MAX, autoTdp = true, underclock = Underclock.OFF), null, 0, TuneSource.DEVICE, "Device")
            .startsWith("AutoTDP Balanced · Underclock Off"))
        val line = powerLine(TuneProfile(tier = PowerTier.MAX, powerTarget = 70, autoTdp = true, underclock = Underclock.OFF), null, 12,
            TuneSource.GAME, "Doom", level = 0.6f)
        assertTrue(line, line.contains("Power 70 %") && line.contains("AutoTDP −40 % now") && line.contains("Heat guard −12 % for now") &&
            line.contains("Underclock Off") && line.endsWith("Game profile"))
        // AutoTDP off: no AutoTDP part, whatever the level says
        assertTrue(!powerLine(TuneProfile(tier = PowerTier.BALANCED), null, 0, TuneSource.DEVICE, "Device", level = 0.5f).contains("AutoTDP"))
    }

    @Test fun theR1TileShowsTheProfileInChargeAndItsLiveCut() {
        TuneStore(ctx).setGlobal(TuneProfile()) // device-wide: AutoTDP off
        TuneStore(ctx).setForKey("com.example.r1", TuneProfile(tier = PowerTier.MAX, autoTdp = true, autoMode = AutoTdpMode.SMOOTH))
        Tuner.onGameLaunch(ctx, "com.example.r1", "R1 game", "com.example.r1")
        Tuner.setLevel(0.7f)
        val st = com.shelf.launcher.device.DeviceControls.read(ctx, com.shelf.launcher.device.DeviceControl.AUTO_TDP)
        assertTrue(st.toString(), st.on && st.toString().contains("Smooth") && st.toString().contains("30 % now"))
        Tuner.onGameEnded(ctx)
        val after = com.shelf.launcher.device.DeviceControls.read(ctx, com.shelf.launcher.device.DeviceControl.AUTO_TDP)
        assertTrue(after.toString(), !after.on)
    }

    private fun pct(f: Float) = (f * 100).roundToInt().toString()
    private fun write(name: String, text: String) {
        val d = File("build/autotdp780").apply { mkdirs() }
        File(d, name).writeText(text)
    }
}
