package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.BackgroundStyle
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.LayoutPresetStore
import com.shelf.launcher.data.LayoutPresets
import com.shelf.launcher.data.PresetBackgrounds
import com.shelf.launcher.ui.theme.AppTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** 862 / 863: "Apply with this background" on another layout's preset does both with one press; one of the others behind "more backgrounds" too. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w698dp-h6000dp-port-mdpi")
class PresetsTap862RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    private lateinit var start: Map<String, String>
    private val mine = AppearanceSettings(homeLayout = HomeLayout.CLASSIC, backgroundStyle = BackgroundStyle.ART)
    private var look by mutableStateOf(mine)

    @Before fun before() { Features.warmUiStores(); start = Features.snapshot().mapValues { it.value.toString() }; Features.presetBackBefore.value = "" }
    @After fun after() { Features.restore(start); presetsBrowse = null }

    private fun show(layout: HomeLayout) {
        presetsBrowse = layout
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { Column { PresetsCard(look, AppTheme.VOLT, { look = it }, {}) } } }
        frames(20)
    }
    private fun press(text: String, i: Int = 0) {
        compose.onAllNodes(hasText(text).and(hasClickAction()), useUnmergedTree = false)[i].performSemanticsAction(SemanticsActions.OnClick)
        frames(20)
    }

    @Test fun onePressAppliesBoth() {
        val p = LayoutPresets.forLayout(HomeLayout.GRID).first()
        show(HomeLayout.GRID); press("Apply with this background")
        assertEquals(HomeLayout.GRID, look.homeLayout)
        assertTrue("${look.backgroundStyle} ${look.sceneTheme}", PresetBackgrounds.isOn(PresetBackgrounds.of(p.id)!!, look))
        assertEquals(p.id, LayoutPresetStore(androidx.test.core.app.ApplicationProvider.getApplicationContext()).activeId())
    }

    @Test fun oneOfTheOthers() {
        val p = LayoutPresets.forLayout(HomeLayout.GRID).first(); val all = PresetBackgrounds.all(p.id)
        show(HomeLayout.GRID); press("${all.size - 1} more backgrounds"); press(all[2].name); press("Apply with this background")
        assertEquals(HomeLayout.GRID, look.homeLayout)
        assertTrue("${look.sceneTheme}", PresetBackgrounds.isOn(all[2], look))
        press("Back to my background")
        assertEquals(BackgroundStyle.ART, look.backgroundStyle)
    }

    @Test fun onTheLayoutInUseAPictureIsEnough() {
        val p = LayoutPresets.forLayout(HomeLayout.CLASSIC).first(); val all = PresetBackgrounds.all(p.id)
        show(HomeLayout.CLASSIC); press("${all.size - 1} more backgrounds"); press(all[1].name)
        assertTrue("${look.sceneTheme}", PresetBackgrounds.isOn(all[1], look))
    }
}
