package com.shelf.launcher.device.tune

import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.util.concurrent.TimeUnit

/** 838, D672: from one game straight to the next - the tuner's loop (AutoTDP, the heat guard) stays. */
@RunWith(RobolectricTestRunner::class)
class TuneSwitch838Test {
    private val app = ApplicationProvider.getApplicationContext<android.app.Application>()

    @Test fun switchingGamesKeepsTheLoopAndEndingOneStopsIt() {
        val shadow = shadowOf(app)
        TuneService.ensure(app)
        val start = shadow.nextStartedService
        assertNotNull("started for the first game", start)
        val service = Robolectric.buildService(TuneService::class.java, start).create().startCommand(0, 1)
        // The first game ends and the next one begins in one go.
        TuneService.stop(app)
        TuneService.ensure(app)
        shadowOf(Looper.getMainLooper()).idleFor(5, TimeUnit.SECONDS)
        assertNull("the loop the second game needs was stopped", shadow.nextStoppedService)
        // No game any more.
        TuneService.stop(app)
        shadowOf(Looper.getMainLooper()).idleFor(5, TimeUnit.SECONDS)
        assertNotNull("still running without a game", shadow.nextStoppedService)
        service.destroy()
        // And it starts again for the next one.
        TuneService.ensure(app)
        assertNotNull("not started again", shadow.nextStartedService)
        // Not needed any more before it came up: it ends itself.
        TuneService.stop(app)
        val late = Robolectric.buildService(TuneService::class.java, start).create()
        assertEquals(android.app.Service.START_NOT_STICKY, late.get().onStartCommand(start, 0, 2))
        late.destroy()
    }
}
