package com.shelf.launcher.device.tune

import android.content.Context
import androidx.test.core.app.ApplicationProvider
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
 * 782 (owner: "Make the other performance-related controls follow the same profile-scoping rules ... one shared performance-control
 * action system ... Add regression tests for all profile sources, control entry points, game switching and persistence").
 * Every control (Power tier, AutoTDP, Underclock, the Quick Settings / notification power cycle) through every entry point (R1 tile =
 * DeviceControls.next, the notification's power action = GameNotification.handle, Quick Settings / overlay = perfPress), from every
 * profile source (game, app, console, emulator, device-wide, QA test, no game). On the QA app's SIMULATED tuner - no real clocks.
 */
@RunWith(RobolectricTestRunner::class)
class PerfControls782Test {
    private lateinit var ctx: Context
    private val store get() = TuneStore(ctx)
    private val controls = Tuner.PerfControl.values().toList()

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

    /** A profile with every field a control must leave alone set to something unusual. */
    private val rich = TuneProfile(tier = PowerTier.BALANCED, powerTarget = 70, governor = GovernorChoice.POWERSAVE, underclock = Underclock.OFF,
        cpuFloor = 20, gpuFloor = 10, primeBoost = 90, fan = FanMode.SMART, refreshHz = 90, autoTdp = false)

    /** The fields no control touches - they must survive every press, save and undo. */
    private fun untouched(p: TuneProfile) = listOf(p.powerTarget, p.governor, p.cpuFloor, p.gpuFloor, p.primeBoost, p.fan, p.refreshHz)

    /** The entry points: R1 tile, the notification's power action, Quick Settings / overlay (perfPress). */
    private fun press(entry: String, c: Tuner.PerfControl) {
        when (entry) {
            "r1" -> {
                val dc = when (c) { Tuner.PerfControl.TIER -> DeviceControl.CPU_CAP; Tuner.PerfControl.AUTO_TDP -> DeviceControl.AUTO_TDP
                    Tuner.PerfControl.UNDERCLOCK -> DeviceControl.UNDERCLOCK; Tuner.PerfControl.POWER_CYCLE -> null }
                if (dc != null) assertTrue(DeviceControls.next(ctx, dc)) else perfPress(ctx, c)
            }
            "notification" -> if (c == Tuner.PerfControl.POWER_CYCLE) GameNotification.handle(ctx, "power") else perfPress(ctx, c)
            else -> perfPress(ctx, c)
        }
    }

    /** What every display reads (R1 tiles, Quick Settings tiles, overlay chips): the profile in charge. */
    private fun assertDisplaysAgree() {
        val live = Tuner.status.value.profile
        assertEquals(live, perfShown(ctx))
        assertEquals(live, DeviceControls.perfProfile(ctx))
        val cap = DeviceControls.read(ctx, DeviceControl.CPU_CAP).value!!
        assertTrue("$cap vs ${live.tier}", cap.startsWith(live.tier.label))
        assertEquals(live.autoTdp, DeviceControls.read(ctx, DeviceControl.AUTO_TDP).on)
        assertEquals(live.underclocked, DeviceControls.read(ctx, DeviceControl.UNDERCLOCK).on)
    }

    @Test fun aGamesOwnProfileTakesEveryControlFromEveryEntryAndKeepsTheRest() {
        for (entry in listOf("r1", "notification", "qs")) for (c in controls) {
            setUp()
            store.setForKey("/roms/ps2/own.chd", rich)
            Tuner.onGameLaunch(ctx, "/roms/ps2/own.chd", "Own", "org.pcsx2", "PS2", "PS2")
            press(entry, c)
            val saved = store.forKey("/roms/ps2/own.chd")!!
            assertEquals("$entry $c", Tuner.perfStep(c, rich), saved)              // exactly the control's own step, saved
            assertEquals(untouched(rich), untouched(saved))
            assertEquals("$entry $c: device-wide written", TuneProfile(), store.global())
            assertEquals(Tuner.PerfScope.SAVED_PROFILE, Tuner.lastPerfChange!!.scope)
            assertDisplaysAgree()
            assertTrue(Tuner.undoPerf(ctx)); assertEquals(rich, store.forKey("/roms/ps2/own.chd"))
            tearDown()
        }
    }

    @Test fun inheritedProfilesAreNeverWrittenFromAnyEntry() {
        for (source in listOf("console", "emulator", "device")) for (entry in listOf("r1", "notification", "qs")) for (c in controls) {
            setUp()
            store.consoleProfiles = true
            if (source == "console") store.setForKey("plat:PS2", rich)
            if (source == "emulator") store.setForKey("pkg:org.pcsx2", rich)
            if (source == "device") store.setGlobal(rich)
            val sharedBefore = when (source) { "console" -> store.forKey("plat:PS2"); "emulator" -> store.forKey("pkg:org.pcsx2"); else -> store.global() }
            Tuner.onGameLaunch(ctx, "/roms/ps2/inh.chd", "Inh", "org.pcsx2", "PS2", "PS2")
            val before = Tuner.status.value.profile
            press(entry, c)
            val sharedAfter = when (source) { "console" -> store.forKey("plat:PS2"); "emulator" -> store.forKey("pkg:org.pcsx2"); else -> store.global() }
            assertEquals("$source $entry $c: shared profile written", sharedBefore, sharedAfter)
            assertNull("$source $entry $c: a game override made", store.forKey("/roms/ps2/inh.chd"))
            val live = Tuner.status.value.profile
            assertEquals("$source $entry $c", Tuner.perfStep(c, before), live)  // the session runs exactly the step
            assertEquals(untouched(before), untouched(live))
            assertTrue(Tuner.status.value.sessionOnly)
            assertEquals(Tuner.PerfScope.SESSION_ONLY, Tuner.lastPerfChange!!.scope)
            assertDisplaysAgree()
            tearDown()
        }
    }

    @Test fun noGameKeepsEachControlsDeviceWideBehaviour() {
        for (c in controls) {
            setUp()
            Tuner.applyGlobal(ctx)
            val ch = Tuner.perfAction(ctx, c)
            assertEquals(Tuner.PerfScope.DEVICE_WIDE, ch.scope)
            assertTrue(ch.message.endsWith("device-wide"))
            assertTrue("$c changed the device-wide profile", store.global() != TuneProfile())
            assertTrue(Tuner.undoPerf(ctx)); assertEquals(TuneProfile(), store.global())
            tearDown()
        }
    }

    @Test fun aQaTestProfileNeverReachesASavedProfile() {
        store.setForKey("/roms/gba/q.gba", rich)
        Tuner.setTestProfile(ctx, TuneProfile(tier = PowerTier.MAX)); Thread.sleep(80)
        Tuner.onGameLaunch(ctx, "/roms/gba/q.gba", "Q", "x", "GBA", "GBA")
        for (c in controls) { perfPress(ctx, c); assertEquals(Tuner.PerfScope.SESSION_ONLY, Tuner.lastPerfChange!!.scope) }
        assertFalse(Tuner.canSaveSessionPerf); assertNull(Tuner.saveSessionPerfForGame(ctx))
        assertEquals(rich, store.forKey("/roms/gba/q.gba")); assertEquals(TuneProfile(), store.global())
    }

    @Test fun sessionChangesAddUpSaveTogetherAndEndWithTheSession() {
        store.setForKey("plat:SNES", rich); store.consoleProfiles = true
        Tuner.onGameLaunch(ctx, "/roms/snes/a.sfc", "A", "org.retroarch", "SNES", "SNES")
        perfPress(ctx, Tuner.PerfControl.TIER); perfPress(ctx, Tuner.PerfControl.AUTO_TDP); perfPress(ctx, Tuner.PerfControl.UNDERCLOCK)
        val live = Tuner.status.value.profile
        assertEquals(Tuner.perfStep(Tuner.PerfControl.UNDERCLOCK, Tuner.perfStep(Tuner.PerfControl.AUTO_TDP, Tuner.perfStep(Tuner.PerfControl.TIER, rich))), live)
        // a game switch (or crash / end): the session's changes are gone, nothing was written
        Tuner.onGameEnded(ctx)
        Tuner.onGameLaunch(ctx, "/roms/snes/a.sfc", "A", "org.retroarch", "SNES", "SNES")
        assertEquals(rich, Tuner.status.value.profile); assertFalse(Tuner.status.value.sessionOnly)
        // again, then saved: all three kept as the game's own, the console profile untouched
        perfPress(ctx, Tuner.PerfControl.TIER); perfPress(ctx, Tuner.PerfControl.UNDERCLOCK)
        val want = Tuner.status.value.profile
        assertEquals(Tuner.PerfScope.SAVED_PROFILE, Tuner.saveSessionPerfForGame(ctx)!!.scope)
        assertEquals(want, store.forKey("/roms/snes/a.sfc")); assertEquals(rich, store.forKey("plat:SNES"))
        assertDisplaysAgree()
    }

    @Test fun undoIsTiedToTheGameAndSessionItWasMadeIn() {
        store.setForKey("/roms/a.gba", rich); store.setForKey("/roms/b.gba", rich)
        Tuner.onGameLaunch(ctx, "/roms/a.gba", "A", "x", "GBA", "GBA")
        perfPress(ctx, Tuner.PerfControl.TIER)
        val aAfter = store.forKey("/roms/a.gba")
        Tuner.onGameEnded(ctx)
        Tuner.onGameLaunch(ctx, "/roms/b.gba", "B", "x", "GBA", "GBA")
        assertFalse(Tuner.canUndoPerf)
        assertFalse(Tuner.undoPerf(ctx))
        assertEquals(aAfter, store.forKey("/roms/a.gba")); assertEquals(rich, store.forKey("/roms/b.gba"))
        assertNull(Tuner.lastPerfChange) // the last change belonged to the other session
    }

    @Test fun anUnrecognisedGameIsDeviceWideAndSaysSo() {
        // an app in front that isn't a library game: no session - never guessed
        Tuner.libraryApps = mapOf("com.example.known" to "Known")
        assertFalse(Tuner.onForeground(ctx, "com.example.unknown"))
        assertFalse(Tuner.gameRunning)
        assertEquals("device-wide", perfScopeShort())
        assertTrue(Tuner.perfTarget().contains("device-wide profile (no game recognised)"))
        val ch = perfPress(ctx, Tuner.PerfControl.POWER_CYCLE)!!
        assertEquals(Tuner.PerfScope.DEVICE_WIDE, ch.scope)
        Tuner.libraryApps = emptyMap()
    }

    /** Owner's edge case 1: a session change writes nothing - after process death there is nothing to restore it from. */
    @Test fun aSessionChangeIsNeverPersisted() {
        store.consoleProfiles = true
        store.setForKey("plat:PS2", rich)
        Tuner.onGameLaunch(ctx, "/roms/ps2/p.chd", "P", "org.pcsx2", "PS2", "PS2")
        val prefs = ctx.getSharedPreferences("tuner", Context.MODE_PRIVATE)
        val before = prefs.all.toMap()
        for (c in controls) perfPress(ctx, c)
        assertTrue(Tuner.status.value.sessionOnly)
        assertEquals("a session change wrote to the saved settings", before, prefs.all.toMap())
        Tuner.onGameEnded(ctx)
        assertEquals("the session's end wrote it (or learned from it)", before, prefs.all.toMap())
    }

    /** Owner's edge case 2: Save keeps only what was in force; the inherited profiles stay as they are. */
    @Test fun saveCopiesOnlyWhatIsInForceAndNeverTouchesTheInheritedProfile() {
        val withExtras = rich.copy(refreshHz = 90, buttonLayout = "XBOX", chargeLimit = true)
        // device-wide inherited: its per-game extras never applied to this game - saving must not switch them on
        store.setGlobal(withExtras)
        Tuner.onGameLaunch(ctx, "/roms/a.gba", "A", "x", "GBA", "GBA")
        perfPress(ctx, Tuner.PerfControl.TIER)
        Tuner.saveSessionPerfForGame(ctx)
        val own = store.forKey("/roms/a.gba")!!
        assertEquals(0, own.refreshHz); assertNull(own.buttonLayout); assertNull(own.chargeLimit)
        assertEquals(Tuner.perfStep(Tuner.PerfControl.TIER, withExtras).copy(refreshHz = 0, buttonLayout = null, chargeLimit = null), own)
        assertEquals(withExtras, store.global())
        Tuner.onGameEnded(ctx)
        // console / emulator inherited: their extras were in force for the game - they come along, the shared profiles untouched
        store.setGlobal(TuneProfile()); store.consoleProfiles = true
        store.setForKey("plat:SNES", withExtras); store.setForKey("pkg:org.retroarch", withExtras)
        Tuner.onGameLaunch(ctx, "/roms/b.sfc", "B", "org.retroarch", "SNES", "SNES")  // the emulator's profile wins over the console's
        assertEquals(TuneSource.EMULATOR, Tuner.status.value.sourceKind)
        perfPress(ctx, Tuner.PerfControl.UNDERCLOCK)
        Tuner.saveSessionPerfForGame(ctx)
        assertEquals(Tuner.perfStep(Tuner.PerfControl.UNDERCLOCK, withExtras), store.forKey("/roms/b.sfc"))
        assertEquals(withExtras, store.forKey("plat:SNES")); assertEquals(withExtras, store.forKey("pkg:org.retroarch"))
        assertEquals(TuneProfile(), store.global())
    }

    /** Owner's edge case 3: undo before and after Save for this game - exactly the state before, never another game. */
    @Test fun undoBeforeAndAfterSave() {
        store.consoleProfiles = true
        store.setForKey("plat:PS2", rich); store.setForKey("/roms/other.chd", rich)
        Tuner.onGameLaunch(ctx, "/roms/u.chd", "U", "org.pcsx2", "PS2", "PS2")
        // before a save: the session change goes
        perfPress(ctx, Tuner.PerfControl.TIER)
        assertTrue(Tuner.undoPerf(ctx))
        assertEquals(rich, Tuner.status.value.profile); assertFalse(Tuner.status.value.sessionOnly)
        // a change, saved, then undone: the saved profile goes AND the session change is back, as just before the save
        perfPress(ctx, Tuner.PerfControl.TIER)
        val session = Tuner.status.value.profile
        Tuner.saveSessionPerfForGame(ctx)
        assertEquals(session, store.forKey("/roms/u.chd")); assertFalse(Tuner.status.value.sessionOnly)
        assertTrue(Tuner.undoPerf(ctx))
        assertNull(store.forKey("/roms/u.chd"))
        assertEquals(session, Tuner.status.value.profile); assertTrue(Tuner.status.value.sessionOnly)
        assertFalse("one undo per change", Tuner.undoPerf(ctx))
        // a press on a game's own profile after a save, undone: back to the saved profile, not before it
        Tuner.saveSessionPerfForGame(ctx)
        val saved = store.forKey("/roms/u.chd")
        perfPress(ctx, Tuner.PerfControl.UNDERCLOCK)
        assertTrue(Tuner.undoPerf(ctx)); assertEquals(saved, store.forKey("/roms/u.chd"))
        // nothing of it reached another game or the shared profile
        assertEquals(rich, store.forKey("/roms/other.chd")); assertEquals(rich, store.forKey("plat:PS2")); assertEquals(TuneProfile(), store.global())
    }

    /**
     * Owner's check: a TuneService restart while a game still runs (the same process - Tuner's memory intact) keeps that game's
     * session as it is - nothing saved, no learned level, no other game's profile applied. (A NEW process starts with no session
     * at all: Tuner.start applies the device-wide profile - see the audit doc's 782 notes for what that does and does not restore.)
     */
    @Test fun aServiceRestartMidGameSavesNothingAndAppliesNoOtherGame() {
        store.consoleProfiles = true
        store.setForKey("plat:PS2", rich); store.setForKey("/roms/other.chd", TuneProfile(tier = PowerTier.ECO))
        Tuner.libraryApps = mapOf("com.example.lib" to "Lib")
        Tuner.onGameLaunch(ctx, "/roms/ps2/r.chd", "R", "org.pcsx2", "PS2", "PS2")
        perfPress(ctx, Tuner.PerfControl.TIER)
        val session = Tuner.session
        val running = Tuner.status.value.profile
        val prefs = ctx.getSharedPreferences("tuner", Context.MODE_PRIVATE).all.toMap()
        val svc = org.robolectric.Robolectric.buildService(TuneService::class.java).create()
        svc.startCommand(0, 1)
        Thread.sleep(300); org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        svc.destroy()
        assertEquals("the session changed", session, Tuner.session)
        assertEquals("the running game's profile changed", running, Tuner.status.value.profile)
        assertTrue(Tuner.status.value.sessionOnly)
        assertEquals("the restart wrote saved settings", prefs, ctx.getSharedPreferences("tuner", Context.MODE_PRIVATE).all.toMap())
        assertEquals(TuneProfile(tier = PowerTier.ECO), store.forKey("/roms/other.chd"))
        Tuner.libraryApps = emptyMap()
    }

    @Test fun theStepsTouchOnlyTheirOwnFields() {
        var p = rich
        repeat(12) { for (c in controls) { p = Tuner.perfStep(c, p); assertEquals(untouched(rich), untouched(p)) } }
        // Underclock Off is only ever changed by the Underclock control
        for (c in listOf(Tuner.PerfControl.TIER, Tuner.PerfControl.AUTO_TDP, Tuner.PerfControl.POWER_CYCLE))
            assertEquals(Underclock.OFF, Tuner.perfStep(c, rich).underclock)
    }
}
