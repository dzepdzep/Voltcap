package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.LayoutPresetStore
import com.shelf.launcher.data.LayoutPresets
import com.shelf.launcher.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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

/** 903 (owner: "Do all five in order", a better first start): five steps, the look picked from pictures, the rest only on request.
 *  VOLTCAP_SHOT903=1 -> app/build/first903. CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
internal open class FirstStart903RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    protected open val size = "flip2"
    private var a by mutableStateOf(AppearanceSettings())
    private var finished = 0
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun nodes() = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
    private fun texts() = nodes().map { it.config[SemanticsProperties.Text].joinToString("") }
    private fun win() = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
    private fun key(code: Int, wait: Int = 40) {
        val t = android.os.SystemClock.uptimeMillis()
        win().dispatchKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_DOWN, code, 0)); win().dispatchKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_UP, code, 0)); frames(wait)
    }
    private fun press(what: String) { compose.onNode(hasText(what, substring = true) and hasClickAction()).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick); frames(40) }
    private fun focused() = compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Focused, true)).fetchSemanticsNodes().lastOrNull()
        ?.config?.getOrNull(SemanticsProperties.Text)?.joinToString(" ")
    private fun step() = texts().first { it.startsWith("Step ") }
    private fun shot(name: String) {
        if (System.getenv("VOLTCAP_SHOT903") == null) return
        frames(20); val w = win(); hardwareShot(w); frames(10)
        java.io.File("build/first903").mkdirs(); java.io.File("build/first903/${size}_$name.png").outputStream().use { hardwareShot(w).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun open(theme: AppTheme = AppTheme.EMBER, big: Boolean = false) {
        com.shelf.launcher.data.Features.warmUiStores()
        a = AppearanceSettings(textScale = if (big) 130 else 100)
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = theme, appearance = a) {
            FirstRunDialog(SetupStatus(214), {}, {}, {}, {}, {}, {}, {}, { finished++ }, appearance = a, theme = theme, onAppearanceChange = { a = it })
        } }
        frames(60)
    }

    @Test fun fiveStepsAndALookFromAPicture() {
        open(); shot("1_welcome")
        assertEquals("Step 1 of 5", step())
        press("Set up Voltcap"); assertEquals("Step 2 of 5", step()); shot("2_permissions")
        press("Next"); shot("3_games"); press("Next"); shot("4_artwork"); press("Next")
        assertEquals("Step 5 of 5", step()); shot("5_home")
        assertTrue("the standard row is the one on", texts().any { it == "✓ Voltcap row" })
        press("Big cover")
        assertEquals(HomeLayout.TILES, a.homeLayout)
        val store = LayoutPresetStore(androidx.test.core.app.ApplicationProvider.getApplicationContext())
        assertEquals("the whole look, not only its layout", "tile_home_cover", store.activeId())
        assertTrue(texts().any { it == "✓ Big cover" }); assertTrue(texts().none { it == "✓ Voltcap row" })
        shot("6_picked")
        press("Case flow"); assertEquals(HomeLayout.CASEFLOW, a.homeLayout); assertEquals("caseflow_std", store.activeId())
        press("Start playing"); assertEquals(1, finished)
    }

    @Test fun theRestOnlyWhenAsked() {
        open(); repeat(4) { press("Next") }
        press("More to set up"); assertEquals("Step 6 of 12 · if you like", step()); assertEquals("nothing to press there: Next", "Next", focused()); shot("7_more")
        repeat(6) { press("Next") }; assertEquals("Step 12 of 12 · if you like", step()); shot("8_last")
        press("Start playing"); assertEquals(1, finished)
    }

    @Test fun theShoulderKeysTurnTheStepsAndStopAtTheEnds() {
        open()
        key(KeyEvent.KEYCODE_BUTTON_L1); assertEquals("Step 1 of 5", step())
        key(KeyEvent.KEYCODE_DPAD_DOWN)
        repeat(4) { key(KeyEvent.KEYCODE_BUTTON_R1); println("903 ${step()} lit: ${focused()}"); assertNotNull("something is lit on ${step()}", focused()) }
        key(KeyEvent.KEYCODE_BUTTON_R1); assertEquals("no round trip", "Step 5 of 5", step())
        assertTrue("the look that is on is lit: ${focused()}", focused().orEmpty().contains("Voltcap row"))
        key(KeyEvent.KEYCODE_DPAD_RIGHT); shot("9_keys"); assertTrue(focused().orEmpty().contains("Big cover"))
        key(KeyEvent.KEYCODE_DPAD_CENTER); assertEquals(HomeLayout.TILES, a.homeLayout)
        assertTrue("still on it", focused().orEmpty().contains("Big cover"))
        key(KeyEvent.KEYCODE_BUTTON_L1); assertEquals("Step 4 of 5", step())
    }

    /** 907 (D948, Thor): a tap on an empty spot, then R1 - nothing had the focus, the window never got the button. */
    @Test fun theShoulderKeysWorkAfterATouch() {
        open(); val w = win()
        fun first(v: android.view.View): android.view.View? = when (v) { is androidx.compose.ui.platform.ViewRootForTest -> v
            is android.view.ViewGroup -> (0 until v.childCount).firstNotNullOfOrNull { first(v.getChildAt(it)) }; else -> null }
        val cv = first(w)!!
        // (what a touch leaves behind: touch mode, and no view with the focus)
        org.robolectric.util.ReflectionHelpers.setField(org.robolectric.util.ReflectionHelpers.getField<Any>(cv, "mAttachInfo"), "mInTouchMode", true)
        cv.clearFocus(); frames(6)
        assertTrue("as after a touch", cv.isInTouchMode && !cv.hasFocus() && focused() == null)
        key(KeyEvent.KEYCODE_BUTTON_R1); assertEquals("Step 2 of 5", step()); assertNotNull("something is lit again", focused())
    }

    @Test fun aLookAtItWhileItLands() {
        open(); repeat(4) { press("Next") }
        press("Spotlight"); press("Have a look"); assertEquals(HomeLayout.SPOT, a.homeLayout)
        assertTrue(texts().any { it.startsWith("Setup paused") })
        key(KeyEvent.KEYCODE_BUTTON_B); assertEquals("Step 5 of 5", step())
    }

    @Test fun allTheLayoutsByNameToo() {
        open(); repeat(4) { press("Next") }
        press("All ${HomeLayout.pickable.size} layouts"); shot("10_all")
        press("Hide the other layouts")
    }

    @Test fun lightAndLarge() {
        open(AppTheme.LOBBY, big = true); shot("11_big_welcome"); repeat(4) { press("Next") }; shot("12_big_home"); press("Easy to see"); shot("13_easy")
        com.shelf.launcher.data.Features.easyToSee.value = false
    }

    @Test fun everyLookIsAPresetWithASmallPicture() {
        val dir = listOf(java.io.File("src/main/res/drawable-nodpi"), java.io.File("app/src/main/res/drawable-nodpi")).first { it.isDirectory }
        StarterLooks.all.forEach { l ->
            val p = LayoutPresets.builtIns.firstOrNull { it.id == l.preset }
            assertNotNull(l.preset, p); assertTrue(l.preset, p!!.layout in HomeLayout.pickable)
            val f = java.io.File(dir, "look_${l.preset}.webp"); assertTrue("${f.name} ${f.length()}", f.length() in 2_000..40_000)
        }
        assertEquals("different layouts", StarterLooks.all.size, StarterLooks.all.map { l -> LayoutPresets.builtIns.first { it.id == l.preset }.layout }.distinct().size)
        assertEquals("row_std", StarterLooks.inUse(null, HomeLayout.CLASSIC)); assertEquals(null, StarterLooks.inUse("row_std", HomeLayout.HERO))
    }
}

@Config(qualifiers = "w640dp-h480dp-land-hdpi") internal class FirstStart903bRoboTest : FirstStart903RoboTest() { override val size = "nova" }
@Config(qualifiers = "w640dp-h427dp-land-hdpi") internal class FirstStart903cRoboTest : FirstStart903RoboTest() { override val size = "konkr" }
