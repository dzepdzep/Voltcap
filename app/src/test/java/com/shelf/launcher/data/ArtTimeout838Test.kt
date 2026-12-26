package com.shelf.launcher.data

import android.app.Service
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

/** Update 838 (D683): Android 15 gives a download service six hours a day; one that isn't gone by then takes the app with it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ArtTimeout838Test {
    @Test fun theArtServiceStopsWhenItsTimeIsUp() {
        val s = Robolectric.buildService(ArtDownloadService::class.java).create().startCommand(0, 1).get()
        s.onTimeout(1, 1)
        assertTrue(shadowOf(s).isStoppedBySelf)
        assertTrue(shadowOf(s).isForegroundStopped)
    }

    /** Every service of a kind with a time limit has an answer to it. */
    @Test fun everyTimeLimitedServiceAnswers() {
        val xml = File("src/main/AndroidManifest.xml").readText()
        val limited = Regex("<service\\b[^>]*>").findAll(xml).map { it.value }.filter { Regex("foregroundServiceType=\"[^\"]*(dataSync|mediaProcessing|shortService)").containsMatchIn(it) }
            .mapNotNull { Regex("android:name=\"([^\"]+)\"").find(it)?.groupValues?.get(1) }.toList()
        assertTrue("$limited", limited.any { it.endsWith("ArtDownloadService") })
        limited.filter { !it.startsWith("androidx.") }.forEach { n ->
            val c = Class.forName(if (n.startsWith(".")) "com.shelf.launcher$n" else n)
            val m = c.getMethod("onTimeout", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
            assertEquals("$n leaves its time limit to Android", false, m.declaringClass == Service::class.java)
        }
    }
}
