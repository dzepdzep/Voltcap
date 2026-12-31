package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import com.shelf.launcher.ui.theme.ShelfTheme
import com.shelf.launcher.ui.theme.contrastRatio
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 901 (owner: "Do all five in order"): Easy to see - one switch, over your settings, on every theme and round the game you are on in every home. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h300dp-land-mdpi")
class EasySee901RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @After fun off() { Features.easyToSee.value = false; StyleNav.reset() }
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    @Test fun offByDefault() = assertFalse(Features.easyToSee.default)

    @Test fun theWritingIsStrongOnEveryBackground() {
        for (v in 0..255 step 5) for (c in listOf(Color(v, v, v), Color(v, 40, 60), Color(30, v, 90), Color(20, 60, v))) {
            assertTrue("$c", contrastRatio(EasySee.text(c), c) >= 4.5f)
            assertTrue("$c", contrastRatio(EasySee.muted(c), c) >= minOf(7f, contrastRatio(EasySee.text(c), c)) - 0.01f)
        }
    }

    @Test fun everyThemeReadsAndYourSettingsStay() {
        var theme by androidx.compose.runtime.mutableStateOf(AppTheme.entries.first())
        val look = AppearanceSettings()
        var c: com.shelf.launcher.ui.theme.ShelfColors? = null; var scale = 0f
        compose.mainClock.autoAdvance = false
        Features.easyToSee.value = true
        compose.setContent { ShelfLauncherTheme(appTheme = theme, appearance = look) { c = ShelfTheme.colors; scale = androidx.compose.ui.platform.LocalDensity.current.fontScale } }
        val bad = ArrayList<String>()
        for (t in AppTheme.entries) {
            theme = t; frames(3); val s = c!!
            for ((n, bg) in listOf("background" to s.background, "panel" to s.surfaceRaised)) {
                contrastRatio(s.textPrimary, bg).let { if (it < 6.5f) bad += "$t text on $n $it" }
                contrastRatio(s.textMuted, bg).let { if (it < 6.5f) bad += "$t quiet text on $n $it" }
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
        assertEquals("916: Easy to see makes no letters bigger", 1f, scale, 0.01f); assertEquals(100, look.textScale)
        Features.easyToSee.value = false; frames(3)
        assertEquals(1f, scale, 0.01f)
    }

    /** White inside dark, inside the piece's own bounds; gone with the switch off and while the D-pad is on a menu. */
    @Test fun theFrameIsRoundWhatYouAreOn() {
        var view: android.view.View? = null
        compose.mainClock.autoAdvance = false
        compose.setContent { view = androidx.compose.ui.platform.LocalView.current; Box(Modifier.size(200.dp).qaLit(true, corner = 0.dp).background(Color.Red, RoundedCornerShape(0.dp))) }
        fun at(x: Int): Int { frames(2); val b = android.graphics.Bitmap.createBitmap(view!!.width, view!!.height, android.graphics.Bitmap.Config.ARGB_8888); view!!.draw(android.graphics.Canvas(b)); return b.getPixel(x, 100) }
        val red = android.graphics.Color.RED
        assertEquals(red, at(3))
        Features.easyToSee.value = true
        assertEquals(android.graphics.Color.WHITE, at(3)); assertTrue(at(0) != red && at(0) != android.graphics.Color.WHITE); assertEquals(red, at(10))
        StyleNav.zone = StyleNav.Zone.SIDE
        assertEquals(red, at(3))
    }

    /** 916 (owner: the bigger text sizes looked wrong): one saved before shows as Normal; Small stays yours. */
    @Test fun aBiggerSavedTextSizeShowsAsNormal() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val prefs = ctx.getSharedPreferences("appearance", android.content.Context.MODE_PRIVATE)
        for ((saved, shown) in listOf(115 to 100, 130 to 100, 100 to 100, 90 to 90)) {
            prefs.edit().putInt("text_scale", saved).commit()
            assertEquals("saved $saved", shown, com.shelf.launcher.data.AppearanceStore(ctx).load().textScale)
        }
        prefs.edit().remove("text_scale").commit()
    }
}
