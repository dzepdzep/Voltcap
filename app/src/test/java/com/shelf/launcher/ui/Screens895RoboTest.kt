package com.shelf.launcher.ui

import android.app.Presentation
import android.content.Context
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.SecondScreenSaver
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowDisplayManager
import org.robolectric.shadows.ShadowLooper
import java.time.Duration

/** 895 (owner, 30 Dec: "when there is a 2 screen device one times out, screensaver or dims, while the other doesn't, even only in app"). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w790dp-h444dp-land-389dpi")
class Screens895RoboTest {
    private lateinit var a: ComponentActivity
    private lateinit var second: Presentation
    private lateinit var layer: View

    @Before fun up() {
        a = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        Features.init(a)
        Features.screensTogether.value = true
        Features.secondDimAfter.value = 60
        Features.secondDimBacklight.value = true
        val id = ShadowDisplayManager.addDisplay("w620dp-h516dp-land")
        second = Presentation(a, (a.getSystemService(Context.DISPLAY_SERVICE) as android.hardware.display.DisplayManager).getDisplay(id))
        layer = View(a)
        second.setContentView(FrameLayout(a).apply { addView(layer) })
        second.show()
        SecondDim.saver(false)
        SecondDim.attach(second.window, layer, a)
    }
    @After fun down() { SecondDim.saver(false); SecondDim.detach(layer); runCatching { second.dismiss() }; Features.screensTogether.value = true }

    private fun rest(s: Long) = shadowOf(android.os.Looper.getMainLooper()).idleFor(Duration.ofSeconds(s))
    private val main get() = SecondDim.mainLayerForTest

    @Test fun bothDimAndWakeAtTheSameMoment() {
        rest(58); assertFalse(SecondDim.dimmed); assertNull(main)
        rest(5)
        assertTrue(SecondDim.dimmed); assertNotNull("the main screen stays bright", main)
        assertEquals(layer.alpha, main!!.alpha, 0.01f); assertTrue(layer.alpha > 0.2f)
        val lp = main!!.layoutParams as WindowManager.LayoutParams
        assertTrue("it must not take the touches", lp.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE != 0)
        assertTrue("nor the keys", lp.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE != 0)
        assertEquals(second.window!!.attributes.screenBrightness, lp.screenBrightness, 0.001f)
        layer.performClick() // a touch on the second screen wakes both
        assertFalse(SecondDim.dimmed); assertNull(main); assertEquals(0f, layer.alpha, 0f)
    }

    @Test fun switchedOffOnlyTheSecondOneDims() {
        Features.screensTogether.value = false
        rest(63); assertTrue(SecondDim.dimmed); assertNull(main)
    }

    @Test fun neverMeansNeitherDims() {
        Features.secondDimAfter.value = 0; SecondDim.settingsChanged()
        rest(600); assertFalse(SecondDim.dimmed); assertNull(main)
    }

    @Test fun theScreensaverHasBothScreensToItself() {
        rest(63); assertNotNull(main)
        SecondDim.saver(true)
        assertNull(main); assertFalse("the second one stayed dark under the screensaver", SecondDim.dimmed)
        rest(300); assertFalse(SecondDim.dimmed); assertNull(main)
        SecondDim.saver(false)
        rest(63); assertTrue(SecondDim.dimmed); assertNotNull(main)
    }

    @Test fun keptViewStillDimsUnderTheScreensaver() {
        SecondDim.saver(true, keep = true)
        rest(63); assertTrue(SecondDim.dimmed); assertNull("never over the screensaver", main)
    }

    @Test fun readingKeepsBothLit() {
        SecondDim.watch(true)
        rest(200); assertFalse(SecondDim.dimmed)
        SecondDim.watch(false)
        rest(10); assertTrue(SecondDim.dimmed)
    }

    /** Before: a Dialog's keys never reached the activity, so the second screen went dark in the middle of using Settings. */
    @Test fun keysInAWindowCount() {
        a.setContent { ScaledDialog({}) { Box(Modifier.fillMaxSize()) } }
        ShadowLooper.idleMainLooper()
        val w = ShadowDialog.getLatestDialog().window!!
        SecondDim.poke()
        repeat(4) { rest(40); w.callback.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN)) }
        assertFalse("dimmed while in use", SecondDim.dimmed)
        rest(63); assertTrue(SecondDim.dimmed)
        w.callback.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN))
        assertFalse(SecondDim.dimmed); assertNull(main)
    }

    /** The never picked "Black" is the same screensaver as on the main screen; whatever was picked stays. */
    @Test fun theScreensaverIsOnBothUnlessYouPicked() {
        assertEquals(SecondScreenSaver.SAME, SecondScreenSaver.shown(SecondScreenSaver.BLACK, picked = false, together = true))
        assertEquals(SecondScreenSaver.BLACK, SecondScreenSaver.shown(SecondScreenSaver.BLACK, picked = true, together = true))
        assertEquals(SecondScreenSaver.BLACK, SecondScreenSaver.shown(SecondScreenSaver.BLACK, picked = false, together = false))
        for (m in SecondScreenSaver.values().filter { it != SecondScreenSaver.BLACK })
            assertEquals(m, SecondScreenSaver.shown(m, picked = false, together = true))
    }
}
