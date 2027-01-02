package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.HomeLayout
import org.junit.Assert.assertEquals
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

/** 956: the layouts as pictures: each one in exactly one group, the one in use lit as it opens, every one reached with the D-pad, nothing changed
 *  before Apply. Pictures: app/build/gallery956 (CLOUD RENDER). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
internal open class LayoutGallery956RoboTest {
    private val compose = oneThreadComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    protected open val size = "flip2"
    private val applied = mutableListOf<HomeLayout>()
    private var closed = 0
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun win() = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
    private fun key(code: Int, wait: Int = 30) {
        val t = android.os.SystemClock.uptimeMillis()
        win().dispatchKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_DOWN, code, 0)); win().dispatchKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_UP, code, 0)); frames(wait)
    }
    private fun lit(): String? = compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Focused, true)).fetchSemanticsNodes().lastOrNull()?.config?.let { c ->
        c.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ") ?: c.getOrNull(SemanticsProperties.Text)?.joinToString(" ") }
    private fun shot(name: String) {
        repeat(6) { Thread.sleep(30); frames(4) }; val w = win(); hardwareShot(w); repeat(4) { Thread.sleep(30); frames(4) }
        java.io.File("build/gallery956").mkdirs(); java.io.File("build/gallery956/${size}_$name.png").outputStream().use { hardwareShot(w).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun open(active: HomeLayout, big: Boolean = false) {
        com.shelf.launcher.data.Features.warmUiStores()
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appearance = AppearanceSettings(textScale = if (big) 130 else 100)) {
            LayoutPickerDialog("Home layout", "Press one to choose it, then Apply. Each layout keeps its own options.", active, { applied += it }, { closed++ }, optionsLabel = "Options for ${active.label}…")
        } }
        frames(60)
    }

    @Test fun everyLayoutInOneGroup() {
        assertEquals(HomeLayout.pickable.toSet(), LayoutGroups.all.flatMap { it.layouts }.toSet())
        assertEquals(HomeLayout.pickable.size, LayoutGroups.all.sumOf { it.layouts.size })
        val flat = LayoutGroups.all.flatMap { g -> listOf(null) + g.layouts }
        HomeLayout.pickable.forEach { assertEquals(it, flat[LayoutGroups.indexOf(it)]); assertTrue("${it.label}: ${LayoutGroups.line(it)}", LayoutGroups.line(it).length in 10..56) }
    }

    @Test fun opensOnTheOneInUseAndOnlyApplyChangesIt() {
        open(HomeLayout.CUBE); shot("cube")
        assertEquals("Cube menu, in use", lit())
        key(KeyEvent.KEYCODE_DPAD_RIGHT); assertEquals("Blades (2005)", lit())
        key(KeyEvent.KEYCODE_DPAD_CENTER); assertTrue("nothing applied yet", applied.isEmpty()); assertEquals("Apply Blades (2005)", lit()); shot("chosen")
        key(KeyEvent.KEYCODE_DPAD_CENTER); assertEquals(listOf(HomeLayout.BLADES), applied); assertEquals(1, closed)
    }

    @Test fun backLeavesEverything() { open(HomeLayout.CLASSIC); key(KeyEvent.KEYCODE_BACK); assertTrue(applied.isEmpty()); assertEquals(1, closed) }

    /** Right runs through every layout in order and ends at the last; then up, row by row, to the first row and out of the list; down again to the buttons. */
    @Test fun theDpadReachesEveryLayout() {
        open(HomeLayout.CLASSIC); shot("first")
        val order = LayoutGroups.all.flatMap { it.layouts }; val seen = mutableListOf<String?>(lit()?.removeSuffix(", in use"))
        repeat(order.size - 1) { key(KeyEvent.KEYCODE_DPAD_RIGHT, 24); seen += lit() }
        assertEquals(order.map { it.label }, seen)
        shot("last")
        val up = mutableListOf<String?>(); var n = 0
        while (n++ < 40 && lit() != "Close") { up += lit(); key(KeyEvent.KEYCODE_DPAD_UP, 24) }
        assertEquals("no stop twice, out at the top: $up", up.distinct(), up); assertEquals("Close", lit()); assertTrue("$up", up.size in 11..30)
        n = 0; while (n++ < 40 && lit()?.startsWith("Options") != true && lit() != "Cancel") key(KeyEvent.KEYCODE_DPAD_DOWN, 24)
        assertTrue("down to the buttons: ${lit()}", n in 11..32)
    }

    /** Held down, a key every 50 ms: it runs to the last row and on to the buttons, and stays there (nothing still on its way pulls the focus back). */
    @Test fun heldDownItEndsAtTheButtons() {
        open(HomeLayout.CLASSIC)
        repeat(40) { key(KeyEvent.KEYCODE_DPAD_DOWN, 3) }; frames(60)
        val a = lit(); assertTrue("$a", a != null && LayoutGroups.all.flatMap { it.layouts }.none { it.label == a.removeSuffix(", in use") })
        val seen = mutableListOf(a); repeat(4) { key(KeyEvent.KEYCODE_DPAD_LEFT, 6); seen += lit() }; repeat(4) { key(KeyEvent.KEYCODE_DPAD_RIGHT, 6); seen += lit() }
        assertTrue("$seen", "Cancel" in seen)
    }

    @Test fun largeText() { open(HomeLayout.COVERDETAILS, big = true); shot("big"); assertEquals("Coverflow details, in use", lit()) }

    /** Settings: one picture and what it is; the gallery opens from it, and a press there is the whole pick. */
    @Test fun inSettingsAPressShowsIt() {
        com.shelf.launcher.data.Features.warmUiStores(); compose.mainClock.autoAdvance = false
        var browse = HomeLayout.CLASSIC
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { LayoutGalleryDialog(HomeLayout.CLASSIC, HomeLayout.CLASSIC, { closed++ }) { browse = it } } }
        frames(60); key(KeyEvent.KEYCODE_DPAD_RIGHT); key(KeyEvent.KEYCODE_DPAD_CENTER)
        assertEquals(HomeLayout.TILES, browse); assertEquals(1, closed)
    }
}

@Config(qualifiers = "w640dp-h427dp-land-hdpi")
internal class LayoutGallery956KonkrRoboTest : LayoutGallery956RoboTest() { override val size = "konkr" }

@Config(qualifiers = "w640dp-h480dp-land-hdpi")
internal class LayoutGallery956NovaRoboTest : LayoutGallery956RoboTest() { override val size = "nova" }
