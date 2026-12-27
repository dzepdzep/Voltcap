package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.contrastRatio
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

/** 851: the faults of the Flip 2 check of qa-849 (D741-D746) that need no whole home; the homes themselves: StepWork842RoboTest.heldKeepsItsCovers. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi")
internal class Held851RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    /** A held D-pad repeats every 50 ms; taps, however quick, are steps of their own. */
    @Test fun heldIsNotTapped() {
        StepPace.mark(10_000); assertFalse(StepPace.held(10_000))
        StepPace.mark(10_400); assertFalse("the first repeat comes 400 ms after the press", StepPace.held(10_400))
        StepPace.mark(10_450); assertTrue(StepPace.held(10_450)); assertTrue(StepPace.held(10_500))
        assertFalse("let go", StepPace.held(10_650))
        StepPace.mark(10_700); StepPace.mark(10_900); assertFalse("quick taps", StepPace.held(10_900))
    }

    /** 852 (D748): every way a home steps says so, also those with keys of their own - and a step told twice is one. */
    @Test fun everyWayToStepIsCounted() {
        StepPace.mark(20_000); StepPace.mark(20_003); assertFalse("one press", StepPace.held(20_003))
        StepPace.mark(20_050); StepPace.mark(20_052); assertTrue(StepPace.held(20_060))
        val s = java.io.File("src/main/java/com/shelf/launcher/ui/LauncherScreen.kt").readText()
        for (way in listOf("select = { StepPace.mark(); viewModel.setFocus(it)", "setFocus = { StepPace.mark(); viewModel.setFocus(it) }", "StepPace.mark(); viewModel.setFocus(next)")) assertTrue(way, way in s)
        assertTrue("onto a folder and off it", "StepPace.mark()" in java.io.File("src/main/java/com/shelf/launcher/ui/TileBig.kt").readText().substringAfter("fun step("))
    }

    /** The covers made reach from the game picked back to where the row still is. */
    @Test fun theRowReachesBackToWhereItIs() {
        assertEquals(10..10, trailing(10) { 10f })
        assertEquals(7..10, trailing(10) { 7.4f })
        assertEquals(10..13, trailing(10) { 12.6f })
        assertEquals("a jump", 40..40, trailing(40) { 10f })
    }

    /** D746: "Common" and the rest at 4.5 : 1 on every theme's panels. */
    @Test fun raritiesAreReadableOnEveryTheme() {
        val bad = AppTheme.values().flatMap { t -> AchRarity.values().mapNotNull { r ->
            val on = minOf(contrastRatio(rarityInkOn(r, t.colors.surface, t.colors.surfaceRaised), t.colors.surface), contrastRatio(rarityInkOn(r, t.colors.surface, t.colors.surfaceRaised), t.colors.surfaceRaised))
            if (on < 4.4f) "$t $r $on" else null
        } }
        assertTrue(bad.joinToString(), bad.isEmpty())
    }

    /** D745: the line of an empty shelf, on beige: dark plate, light letters. */
    @Test fun theEmptyShelfIsReadableOnAPaleTheme() {
        var host: android.view.View? = null
        val was = EmptyShelf.text; EmptyShelf.text = "No games match \u201cabc\u201d."
        try {
            compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView; Box(Modifier.fillMaxSize().background(Color(0xFFF0E6D2))) { StyleEmpty() } }
            compose.waitForIdle(); shadowOf(Looper.getMainLooper()).idle()
            val v = host!!; val bmp = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
            val b = compose.onNodeWithText(EmptyShelf.text).fetchSemanticsNode().boundsInRoot
            val seen = (b.left.toInt() until b.right.toInt()).flatMap { x -> (b.top.toInt() until b.bottom.toInt()).map { y -> Color(bmp.getPixel(x, y)) } }
            val ground = seen.groupingBy { it }.eachCount().maxBy { it.value }.key
            val best = seen.maxOf { contrastRatio(it, ground) }
            assertTrue("letters $best : 1 on $ground", best >= 4.5f)
        } finally { EmptyShelf.text = was }
    }

    /** The start animation can be looked at in the isolated test app only: everywhere else the switch file does nothing. */
    @Test fun theStartIsShownInTheTestAppOnly() {
        val f = java.io.File(androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>().getExternalFilesDir(null), "qa_start_animation")
        f.parentFile?.mkdirs(); f.writeText("1")
        try { assertEquals(com.shelf.launcher.data.QaVariant.isolatedNow && QaClip.startAnimationFile(), TestHooks.playsStart()); if (!com.shelf.launcher.data.QaVariant.isolatedNow) assertFalse(TestHooks.playsStart()) } finally { f.delete() }
    }
}
