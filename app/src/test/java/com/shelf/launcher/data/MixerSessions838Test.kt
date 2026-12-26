package com.shelf.launcher.data

import android.content.Context
import android.provider.Settings
import com.shelf.launcher.device.audio.AudioSessions
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** 838 (D691): the audio sessions the mixer remembers are the ones of this start of the handheld. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MixerSessions838Test {
    private val app get() = RuntimeEnvironment.getApplication()

    private fun remembered(boot: Int): Set<Int> {
        Settings.Global.putInt(app.contentResolver, Settings.Global.BOOT_COUNT, 7)
        app.getSharedPreferences("mixer_sessions", Context.MODE_PRIVATE).edit().clear().putInt("#boot", boot).putString("com.spotify.music", "3881").commit()
        for (f in listOf("loaded")) AudioSessions::class.java.getDeclaredField(f).run { isAccessible = true; setBoolean(AudioSessions, false) }
        AudioSessions::class.java.getDeclaredField("open").run { isAccessible = true; (get(AudioSessions) as MutableMap<*, *>).clear() }
        AudioSessions.players(app)
        return AudioSessions.sessionsFor("com.spotify.music")
    }

    @Test fun keptWhileTheHandheldIsOn() = assertEquals(setOf(3881), remembered(7))
    @Test fun goneAfterARestart() = assertEquals(emptySet<Int>(), remembered(6))
}
