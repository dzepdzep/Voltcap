package com.shelf.launcher.ui

import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import android.widget.TextView
import com.shelf.launcher.data.RaOverlayData
import com.shelf.launcher.data.perf.PerfConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** 838 (D696): the achievements opened over a game keep the place and the comments being read; another list starts at its top. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class RaOverlay838RoboTest {
    private val items = (1..30).map { RaOverlayData.Item(it, "Trophy $it", "Do the thing number $it.", 5, 100f - it, false) }
    private fun state(done: Int) = RaOverlayData.State("Sample Game", done, 30, 5 * done, 150, emptyList(), "Trophy ${done + 1}", null, false, null,
        left = items.drop(done), unlockedList = items.take(done), gameId = 7, all = items, unlockedIds = items.take(done).map { it.id }.toSet())
    private val v by lazy {
        RaOverlayView(RuntimeEnvironment.getApplication(), CoroutineScope(SupervisorJob() + Dispatchers.Main)) {}.apply { fixture = OverlayFixture(null, listOf("Someone" to "Climb the tower first."), false) }
    }
    private fun lay() {
        shadowOf(Looper.getMainLooper()).idle()
        v.measure(View.MeasureSpec.makeMeasureSpec(1280, View.MeasureSpec.AT_MOST), View.MeasureSpec.makeMeasureSpec(720, View.MeasureSpec.AT_MOST))
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
    }
    private fun all(x: View = v): List<View> = listOf(x) + if (x is ViewGroup) (0 until x.childCount).flatMap { all(x.getChildAt(it)) } else emptyList()
    private fun text(t: String) = all().filterIsInstance<TextView>().lastOrNull { it.text.toString().startsWith(t) }
    private val list get() = all().filterIsInstance<ScrollView>().last()
    private fun row(t: String): View { var x: View = text(t)!!; while (!x.hasOnClickListeners()) x = x.parent as View; return x }

    @Test fun whatYouReadStays() {
        v.bind(state(3), PerfConfig()); v.expand(); lay()
        row("Trophy 12").performClick(); lay()
        assertTrue(text("Climb the tower") != null)
        list.scrollTo(0, 300); assertEquals(300, list.scrollY)
        val before = row("Trophy 12")
        v.bind(state(3), PerfConfig()); lay()
        assertTrue("the same again drew the list anew", row("Trophy 12") === before)
        v.bind(state(4), PerfConfig()); lay()
        assertTrue("an unlock closed the comments", text("Climb the tower") != null)
        assertEquals(300, list.scrollY)
        text("Unlocked")!!.performClick(); lay()
        assertEquals("another list starts at its top", 0, list.scrollY)
        assertEquals(null, text("Climb the tower"))
    }
}
