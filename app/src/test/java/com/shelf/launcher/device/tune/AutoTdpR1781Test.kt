package com.shelf.launcher.device.tune

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.shelf.launcher.device.ControlState
import com.shelf.launcher.device.DeviceControl
import com.shelf.launcher.device.DeviceControls
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * 781 (owner, after 780 - the R1 AutoTDP tile, approved design): the press changes the ACTIVE game - its own saved profile (game /
 * Android app), else a session-only change (console, emulator, device-wide, QA test profile) that writes nothing; no game: the
 * device-wide profile as before. Feedback names the profile and whether it is saved or temporary; undo puts it back; save keeps a
 * session change as the game's own; unrelated fields (an explicit Underclock Off) survive; what the tile shows and what it changes
 * agree. On the QA app's SIMULATED tuner (TuneSim) - no real clocks.
 */
@RunWith(RobolectricTestRunner::class)
class AutoTdpR1781Test {
    private lateinit var ctx: Context
    private val store get() = TuneStore(ctx)

    @Before fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences("tuner", Context.MODE_PRIVATE).edit().clear().commit()
        assertTrue(TuneSim.set(true, isolatedQa = true))
        Tuner.resetSupported()
        store.setGlobal(TuneProfile())
    }

    @After fun tearDown() {
        runCatching { Tuner.onGameEnded(ctx) }
        Tuner.setTestProfile(ctx, null); Thread.sleep(50)
        TuneSim.set(false, isolatedQa = true)
        Tuner.resetSupported()
    }

    private fun tile(): ControlState = DeviceControls.read(ctx, DeviceControl.AUTO_TDP)
    /** What the tile shows agrees with the profile in charge (and so with what the next press starts from). */
    private fun assertAgrees() {
        val live = Tuner.status.value.profile
        val t = tile()
        assertEquals("tile on / profile", live.autoTdp, t.on)
        if (live.autoTdp) assertTrue("tile ${t.value} vs ${live.autoMode}", t.value!!.startsWith(live.autoMode.label))
    }

    @Test fun aGamesOwnProfileIsChangedAndSavedKeepingEverythingElse() {
        val own = TuneProfile(tier = PowerTier.MAX, underclock = Underclock.OFF, autoTdp = false)
        store.setForKey("/roms/ps2/x.chd", own)
        Tuner.onGameLaunch(ctx, "/roms/ps2/x.chd", "X", "org.pcsx2", "PS2", "PS2")
        assertEquals(TuneSource.GAME, Tuner.status.value.sourceKind)
        val c = Tuner.cycleAutoTdpActive(ctx)
        assertEquals(Tuner.PerfScope.SAVED_PROFILE, c.scope)
        assertTrue(c.message, c.message.contains("saved in X's profile") && c.message.startsWith("AutoTDP Efficient"))
        val saved = store.forKey("/roms/ps2/x.chd")!!
        assertTrue(saved.autoTdp); assertEquals(AutoTdpMode.EFFICIENT, saved.autoMode)
        assertEquals(Underclock.OFF, saved.underclock); assertEquals(PowerTier.MAX, saved.tier) // unrelated fields kept
        assertEquals(TuneProfile(), store.global())                                             // nothing else written
        assertAgrees()
        // undo: the saved profile as it was
        assertTrue(Tuner.undoPerf(ctx))
        assertEquals(own, store.forKey("/roms/ps2/x.chd")); assertFalse(Tuner.status.value.profile.autoTdp)
        assertAgrees()
    }

    @Test fun anAndroidAppsOwnProfileIsChangedAndSaved() {
        store.setForKey("pkg:com.example.app", TuneProfile(autoTdp = true, autoMode = AutoTdpMode.SMOOTH))
        Tuner.onGameLaunch(ctx, "com.example.app", "App", "com.example.app")
        assertEquals(TuneSource.APP, Tuner.status.value.sourceKind)
        val c = Tuner.cycleAutoTdpActive(ctx)                    // Smooth -> off
        assertEquals(Tuner.PerfScope.SAVED_PROFILE, c.scope); assertFalse(c.autoTdp)
        assertFalse(store.forKey("pkg:com.example.app")!!.autoTdp)
        assertAgrees()
    }

    @Test fun aConsoleProfileIsNeverWrittenTheChangeIsForTheSession() {
        store.consoleProfiles = true
        val console = TuneProfile(tier = PowerTier.BALANCED, autoTdp = false, underclock = Underclock.OFF)
        store.setForKey("plat:PS2", console)
        Tuner.onGameLaunch(ctx, "/roms/ps2/y.chd", "Y", "org.pcsx2", "PS2", "PS2")
        assertEquals(TuneSource.CONSOLE, Tuner.status.value.sourceKind)
        val c = Tuner.cycleAutoTdpActive(ctx)
        assertEquals(Tuner.PerfScope.SESSION_ONLY, c.scope)
        assertTrue(c.message, c.message.contains("this session only") && c.message.contains("PS2 profile unchanged"))
        assertEquals(console, store.forKey("plat:PS2"))           // the shared profile: untouched
        assertNull(store.forKey("/roms/ps2/y.chd"))               // no game override made
        assertTrue(Tuner.status.value.sessionOnly && Tuner.status.value.profile.autoTdp)
        assertEquals(Underclock.OFF, Tuner.status.value.profile.underclock)
        assertAgrees()
        assertTrue(tile().value!!.endsWith("session"))
        // the session ends: the change is gone, nothing was saved
        Tuner.onGameEnded(ctx)
        Tuner.onGameLaunch(ctx, "/roms/ps2/y.chd", "Y", "org.pcsx2", "PS2", "PS2")
        assertFalse(Tuner.status.value.profile.autoTdp); assertFalse(Tuner.status.value.sessionOnly)
    }

    @Test fun anEmulatorOrDeviceWideProfileIsSessionOnlyAndCanBeSavedForTheGame() {
        store.setForKey("pkg:org.retroarch", TuneProfile(tier = PowerTier.SAVER))
        Tuner.onGameLaunch(ctx, "/roms/snes/z.sfc", "Z", "org.retroarch", "SNES", "SNES")
        assertEquals(TuneSource.EMULATOR, Tuner.status.value.sourceKind)
        assertEquals(Tuner.PerfScope.SESSION_ONLY, Tuner.cycleAutoTdpActive(ctx).scope)
        assertEquals(TuneProfile(tier = PowerTier.SAVER), store.forKey("pkg:org.retroarch"))
        // save for this game: the game's own profile = what runs now; the emulator's stays as it was
        assertTrue(Tuner.canSaveSessionPerf)
        val s = Tuner.saveSessionPerfForGame(ctx)!!
        assertEquals(Tuner.PerfScope.SAVED_PROFILE, s.scope)
        val own = store.forKey("/roms/snes/z.sfc")!!
        assertTrue(own.autoTdp && own.tier == PowerTier.SAVER)
        assertEquals(TuneProfile(tier = PowerTier.SAVER), store.forKey("pkg:org.retroarch"))
        assertEquals(TuneSource.GAME, Tuner.status.value.sourceKind); assertFalse(Tuner.status.value.sessionOnly)
        assertAgrees()
        // undo the save: the game has no own profile again
        assertTrue(Tuner.undoPerf(ctx)); assertNull(store.forKey("/roms/snes/z.sfc"))
        // device-wide inherited: also session-only
        Tuner.onGameEnded(ctx)
        Tuner.onGameLaunch(ctx, "com.example.other", "Other", "com.example.other")
        assertEquals(TuneSource.DEVICE, Tuner.status.value.sourceKind)
        assertEquals(Tuner.PerfScope.SESSION_ONLY, Tuner.cycleAutoTdpActive(ctx).scope)
        assertEquals(TuneProfile(), store.global())
        assertAgrees()
    }

    @Test fun noGameKeepsTheDeviceWideBehaviour() {
        Tuner.applyGlobal(ctx)
        val c = Tuner.cycleAutoTdpActive(ctx)
        assertEquals(Tuner.PerfScope.DEVICE_WIDE, c.scope)
        assertTrue(store.global().autoTdp)
        assertTrue(Tuner.undoPerf(ctx)); assertFalse(store.global().autoTdp)
    }

    @Test fun aQaTestProfileNeverWritesASavedProfile() {
        store.setForKey("/roms/gba/q.gba", TuneProfile(autoTdp = false))
        Tuner.setTestProfile(ctx, TuneProfile(tier = PowerTier.MAX)); Thread.sleep(80)
        Tuner.onGameLaunch(ctx, "/roms/gba/q.gba", "Q", "it.dbtecno.pizzaboypro", "GBA", "GBA")
        assertEquals(TuneSource.QA_TEST, Tuner.status.value.sourceKind)
        val c = Tuner.cycleAutoTdpActive(ctx)
        assertEquals(Tuner.PerfScope.SESSION_ONLY, c.scope)
        assertTrue(c.message.contains("the QA test profile unchanged"))
        assertEquals(TuneProfile(autoTdp = false), store.forKey("/roms/gba/q.gba"))
        assertFalse(Tuner.canSaveSessionPerf); assertNull(Tuner.saveSessionPerfForGame(ctx))
        assertEquals(TuneProfile(autoTdp = false), store.forKey("/roms/gba/q.gba"))
        assertAgrees()
    }

    @Test fun aSessionUndoDoesNotReachIntoTheNextGame() {
        Tuner.onGameLaunch(ctx, "com.example.a", "A", "com.example.a")
        Tuner.cycleAutoTdpActive(ctx)
        Tuner.onGameEnded(ctx)
        Tuner.onGameLaunch(ctx, "com.example.b", "B", "com.example.b")
        assertFalse(Tuner.canUndoPerf)
        assertFalse(Tuner.undoPerf(ctx))
        assertFalse(Tuner.status.value.profile.autoTdp)
    }

    @Test fun aSessionOnlyChangeLearnsNothing() {
        Tuner.onGameLaunch(ctx, "com.example.learn", "Learn", "com.example.learn")   // device-wide: AutoTDP off
        Tuner.cycleAutoTdpActive(ctx)                                                  // session-only: on
        Tuner.setLevel(0.6f)
        Tuner.onGameEnded(ctx)
        assertNull("a session-only change wrote a learned level", store.learnedLevel("com.example.learn"))
        assertNull(store.learnedLevel("uc:com.example.learn"))
        assertNull(store.forKey("com.example.learn"))
    }

    /** Own review: a target found under the battery budget is not re-detected while still on battery (no jumps to full clocks). */
    @Test fun aBudgetTargetIsNotReDetectedOnBattery() {
        val c = AutoTdpController(AutoTdpMode.EFFICIENT, 0)
        var level = 0.85f
        var jumps = 0; var settled = false
        for (t in 1..400) {
            // a light game: 60 fps from level 0.5; at the start level it draws over the 7 W budget, settled well under it
            val fps = 60f * minOf(1f, level / 0.5f)
            val w = 3f + 6f * level
            val out = c.tick(level, TdpInput(fps = fps, batteryW = w, screenHz = 60f))
            if (c.target != null && t > 40) settled = true
            if (settled && out >= 0.99f && level < 0.95f) jumps++
            level = out
        }
        assertTrue("target found", c.target != null)
        assertEquals("jumps to full clocks while on battery", 0, jumps)
        // the charger in: the budget is gone - found again at full clocks
        repeat(40) { level = c.tick(level, TdpInput(fps = 60f * minOf(1f, level / 0.5f), batteryW = null, screenHz = 60f)) }
        assertEquals(60, c.target)
    }

    @Test fun theHintNamesOnlyWhatThePlayerChose() {
        fun st(p: TuneProfile, level: Float = 1f, over: Boolean = false, fps: Float? = 40f) = TunerStatus(profile = p, level = level, budgetOver = over, fps = fps, targetFps = 60)
        val eff = TuneProfile(autoTdp = true, autoMode = AutoTdpMode.EFFICIENT)
        assertTrue(tdpHint(st(eff, over = true))!!.contains("Balanced suits demanding games"))
        assertNull(tdpHint(st(eff)))                                                           // not over the budget: nothing
        assertTrue(tdpHint(st(TuneProfile(autoTdp = true, powerTarget = 70)))!!.contains("70 % power target"))
        assertNull(tdpHint(st(TuneProfile(autoTdp = true, powerTarget = 70), level = 0.6f)))  // AutoTDP has room: not the target's doing
        assertNull(tdpHint(st(TuneProfile(autoTdp = false, powerTarget = 70))))               // AutoTDP off
        assertNull(tdpHint(st(eff, over = true, fps = null)))                                  // no game reading
    }
}
