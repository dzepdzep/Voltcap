package com.shelf.launcher.ui

import android.view.KeyEvent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.museum.Exhibit
import com.shelf.launcher.museum.MuseumContent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 911: Volt Museum with the controller, through the window that really gets the buttons. The rooms aren't drawn here; the walking is the real one. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w853dp-h480dp-land-hdpi")
class MuseumPage911RoboTest {
    private val compose = oneThreadComposeRule()
    @get:Rule val rules: org.junit.rules.RuleChain = org.junit.rules.RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val on = mutableStateOf(true)
    private val done = ArrayList<String>()

    @Before fun clean() { MuseumPlace.walk = null; Features.museumList.value = false; Features.museumThird.value = false; Features.museumHeld.value = ""; Features.museumColours.value = "" }
    @After fun back() { clean() }

    private fun game(i: Int) = Game(name = "Game $i", platform = "SNES", hue = 0, sourceType = SourceType.ROM, romPath = "/roms/$i.sfc", raGameId = i)

    private fun open(n: Int = 11) {
        compose.mainClock.autoAdvance = false
        val ex = (1..n).map { Exhibit("ra:$it", "Game $it", "SNES", 1_766_000_000_000L - it * 86_400_000L, 40, 40, null, game(it).takeIf { g -> g.raGameId != 2 }) }
        val show = MuseumShow(ex, MuseumContent.nothing(true, true, null), { null }, { emptyList() }, { done += "achievements ${it.key}" }, { done += "look ${it.name}" }, { done += "play ${it.name}" })
        compose.setContent {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER) {
                if (on.value) MuseumScreen(show, { on.value = false; done += "left" }, stage = { walk, at ->
                    LaunchedEffect(walk) { while (true) { withFrameNanos { }; walk.step(1f / 60f); walk.facing().let { at(walk.plan.roomAt(walk.x, walk.z)?.id ?: 0, it, walk.near(it)) } } }
                })
            }
        }
        frames(30)
    }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(16))
    }

    private fun press(code: Int, wait: Int = 40) {
        val w = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!
        compose.runOnUiThread { w.callback.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); w.callback.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)) }
        frames(wait)
    }

    private fun sees(t: String) = compose.onAllNodesWithText(t, substring = true).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
    private fun lit(): String {
        val l = compose.onAllNodes(isFocused(), useUnmergedTree = false).fetchSemanticsNodes(atLeastOneRootRequired = false)
        return l.flatMap { it.config.getOrElse(SemanticsProperties.Text) { emptyList() } }.joinToString(" ") { it.text }
    }

    @Test fun walkLookAndComeBack() {
        open()
        fun told() = sees("Next exhibit") || sees("Left side of the screen") // (by the pad, by the finger)
        assertTrue("the buttons are told at the door", told())
        press(KeyEvent.KEYCODE_BUTTON_R1, 170) // glides to the first exhibit
        assertTrue("920: they stood on the last line of the plaque", !told())
        assertTrue("the first exhibit is in front", sees("Look closer")); assertTrue("its plaque says the name, nothing stands on it", !sees("Game 1"))
        press(KeyEvent.KEYCODE_BUTTON_R1, 170)
        press(KeyEvent.KEYCODE_BUTTON_A)
        assertTrue(sees("Mastered on")); assertTrue(sees("All 40 achievements, in hardcore")); assertTrue(sees("isn't on this handheld"))
        assertTrue("a game that isn't here can't be started", !sees("Play"))
        assertEquals("Achievements", lit())
        press(KeyEvent.KEYCODE_BUTTON_B)
        assertTrue("B closes the card, not the museum", !sees("Mastered on") && on.value)
        press(KeyEvent.KEYCODE_BUTTON_B)
        assertEquals(listOf("left"), done)
    }

    @Test fun aSecondPressOfAStartsNoGame() {
        open()
        press(KeyEvent.KEYCODE_BUTTON_R1, 170); press(KeyEvent.KEYCODE_BUTTON_A)
        assertTrue(sees("Play") && sees("See it in 3D"))
        press(KeyEvent.KEYCODE_DPAD_CENTER)
        assertEquals(listOf("achievements ra:1"), done)
        assertTrue("the museum is still there behind it", on.value)
        press(KeyEvent.KEYCODE_DPAD_RIGHT, 10); assertEquals("See it in 3D", lit())
        press(KeyEvent.KEYCODE_DPAD_RIGHT, 10); assertEquals("Play", lit())
        press(KeyEvent.KEYCODE_DPAD_CENTER); assertEquals("play Game 1", done.last())
    }

    @Test fun theMapLeadsToEveryRoomAndExhibit() {
        open()
        press(KeyEvent.KEYCODE_BUTTON_X)
        assertTrue("the room you are in is lit", lit().startsWith("Entrance hall"))
        press(KeyEvent.KEYCODE_DPAD_DOWN, 10); press(KeyEvent.KEYCODE_DPAD_DOWN, 10); assertTrue(lit(), lit().startsWith("Hall of Mastery 2"))
        press(KeyEvent.KEYCODE_DPAD_CENTER)
        assertEquals("walked in", 2, MuseumPlace.walk!!.let { it.plan.roomAt(it.x, it.z)!!.id })
        press(KeyEvent.KEYCODE_BUTTON_X); press(KeyEvent.KEYCODE_BUTTON_R1)
        assertTrue(lit(), lit().startsWith("Game 1"))
        press(KeyEvent.KEYCODE_DPAD_CENTER); assertTrue(sees("Mastered on"))
        press(KeyEvent.KEYCODE_BUTTON_B); assertTrue("back in the list", sees("Your museum"))
        press(KeyEvent.KEYCODE_BUTTON_R1); assertTrue(sees("Old gallery"))
        press(KeyEvent.KEYCODE_BUTTON_B); assertTrue(on.value && !sees("Your museum"))
    }

    @Test fun thePlainListNeedsNoRooms() {
        Features.museumList.value = true
        open()
        assertTrue(lit(), lit().startsWith("Game 1"))
        press(KeyEvent.KEYCODE_DPAD_CENTER); assertTrue(sees("Mastered on"))
        press(KeyEvent.KEYCODE_BUTTON_B); assertTrue(sees("Exhibits") && on.value)
        press(KeyEvent.KEYCODE_BUTTON_B); assertEquals(listOf("left"), done)
    }

    /** 917 (D959): from the list to the rooms in the open museum, B still did what it does in the list: a card led to the list, or out. */
    @Test fun backAfterChangingFromTheListToTheRooms() {
        Features.museumList.value = true
        open()
        compose.runOnUiThread { Features.museumList.value = false }; frames(20)
        press(KeyEvent.KEYCODE_BUTTON_R1, 170); press(KeyEvent.KEYCODE_BUTTON_A); assertTrue(sees("Mastered on"))
        press(KeyEvent.KEYCODE_BUTTON_B)
        assertTrue("the card closes, the rooms are there", on.value && !sees("Mastered on") && !sees("Your museum"))
    }

    @Test fun youComeBackWhereYouStood() {
        open()
        press(KeyEvent.KEYCODE_BUTTON_R1, 170); press(KeyEvent.KEYCODE_BUTTON_R1, 170)
        val w = MuseumPlace.walk!!; val x = w.x; val z = w.z
        press(KeyEvent.KEYCODE_BUTTON_B); compose.runOnUiThread { on.value = true }; frames(30)
        assertEquals(x, MuseumPlace.walk!!.x, 0.05f); assertEquals(z, MuseumPlace.walk!!.z, 0.05f)
        assertTrue("before the same picture", compose.onAllNodes(androidx.compose.ui.test.hasContentDescription("Look closer at Game 2", substring = true), useUnmergedTree = true)
            .fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty())
    }

    /** 917 (D956): the 3D view goes into a window that is on the screen already, never into one that is still opening. */
    @Test fun theRoomsWaitForTheirWindow() {
        val front = mutableStateOf(false); var there = false
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val info = object : androidx.compose.ui.platform.WindowInfo { override val isWindowFocused get() = front.value }
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalWindowInfo provides info) { OnceWindowShows { there = true } }
        }
        frames(30); assertTrue("not before the window shows", !there)
        compose.runOnUiThread { front.value = true }; frames(6); assertTrue("then at once", there)
    }

    @Test fun theRoomsComeInAnyCase() {
        var there = false
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val info = object : androidx.compose.ui.platform.WindowInfo { override val isWindowFocused get() = false }
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalWindowInfo provides info) { OnceWindowShows { there = true } }
        }
        frames(110); assertTrue(there)
    }

    /** 917 (D958): 256 MB for one app says nothing about a handheld with 16 GB. */
    @Test fun aHandheldWithMuchMemoryStartsWithEverything() {
        val c = org.robolectric.RuntimeEnvironment.getApplication()
        val am = c.getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        fun ram(gb: Int) = org.robolectric.Shadows.shadowOf(am).setMemoryInfo(android.app.ActivityManager.MemoryInfo().apply { totalMem = gb * 1024L * 1024L * 1024L })
        org.robolectric.Shadows.shadowOf(am).setMemoryClass(256)
        ram(16); assertTrue(!com.shelf.launcher.device.MemoryBudget.littleRam(c))
        ram(4); assertTrue(com.shelf.launcher.device.MemoryBudget.littleRam(c))
    }

    private fun shot(name: String) { val out = System.getenv("VOLTCAP_MUSEUM") ?: return; val v = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
        val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888); compose.runOnUiThread { v.draw(android.graphics.Canvas(b)) }
        java.io.File("build/museum958").apply { mkdirs() }.let { d -> java.io.File(d, "$name.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }; assertTrue(out.isNotEmpty()) }

    /** 958 (owner, 2 Jan 2027: back to the home screen "also via like pressing start and simply pressing go back"). */
    @Test fun startIsTheSmallMenuWithTheWayBackFirst() {
        open()
        press(KeyEvent.KEYCODE_BUTTON_START); assertTrue(lit(), lit().startsWith("Go back")); shot("menu")
        press(KeyEvent.KEYCODE_BUTTON_START); assertTrue("Start again closes it", on.value && !sees("Go back"))
        press(KeyEvent.KEYCODE_BUTTON_START); press(KeyEvent.KEYCODE_BUTTON_B); assertTrue("B too, and you stay", on.value && !sees("Go back"))
        press(KeyEvent.KEYCODE_BUTTON_START); press(KeyEvent.KEYCODE_DPAD_CENTER); assertEquals(listOf("left"), done)
    }

    @Test fun startWorksInThePlainListToo() {
        Features.museumList.value = true; open()
        press(KeyEvent.KEYCODE_BUTTON_START); assertTrue(lit(), lit().startsWith("Go back")); assertTrue("no table without the rooms", !sees("Yours, in the entrance hall"))
        press(KeyEvent.KEYCODE_DPAD_CENTER); assertEquals(listOf("left"), done)
    }

    /** 958 (owner: "only the user owned console should be there", with a way to change its colour): yours in the middle, and picking it up is the way back. */
    @Test fun pickingUpYourHandheldGoesBack() {
        Features.museumHeld.value = "THOR" // (this test's own device is none of them)
        open()
        press(KeyEvent.KEYCODE_BUTTON_START); press(KeyEvent.KEYCODE_DPAD_DOWN, 10); assertTrue(lit(), lit().startsWith("AYN Thor")); press(KeyEvent.KEYCODE_DPAD_CENTER, 150)
        assertTrue("before the table", sees("AYN Thor") && sees("Rainbow")); assertTrue(lit(), lit().startsWith("Pick it up")); shot("table")
        press(KeyEvent.KEYCODE_DPAD_RIGHT, 10); assertTrue("the next colour", sees("Black")); press(KeyEvent.KEYCODE_DPAD_LEFT, 10); assertTrue(sees("Rainbow")); press(KeyEvent.KEYCODE_DPAD_LEFT, 10); assertTrue("the first one stays", sees("Rainbow"))
        press(KeyEvent.KEYCODE_BUTTON_R1, 10); press(KeyEvent.KEYCODE_DPAD_DOWN, 10); assertTrue(sees("White")); assertEquals("THOR=thor/white", Features.museumColours.value)
        press(KeyEvent.KEYCODE_BUTTON_B); assertTrue("B steps back, not out", on.value && !sees("Pick it up:"))
        assertTrue("the table says what it is for", sees("Pick it up to go back")); press(KeyEvent.KEYCODE_BUTTON_A); assertTrue(lit(), lit().startsWith("Pick it up")); assertTrue(sees("White"))
        press(KeyEvent.KEYCODE_DPAD_CENTER, 4); assertTrue("on its way: no second press, no way out", !sees("Step back")); press(KeyEvent.KEYCODE_BUTTON_B, 4); assertTrue(on.value && done.isEmpty())
        frames(140); assertEquals(listOf("left"), done)
        compose.runOnUiThread { on.value = true }; frames(30); assertEquals("back in by the door", 2.8f, MuseumPlace.walk!!.z, 0.05f)
    }

    @Test fun anotherMakeHasNoTableUntilYouPickOne() {
        open()
        press(KeyEvent.KEYCODE_BUTTON_START); assertTrue(!sees("Yours, in the entrance hall")); press(KeyEvent.KEYCODE_DPAD_DOWN, 10); press(KeyEvent.KEYCODE_DPAD_DOWN, 10); press(KeyEvent.KEYCODE_DPAD_CENTER)
        assertTrue("the look page says so", sees("isn't in the museum yet")); shot("look")
        Features.museumHeld.value = "CLASSIC"; frames(20); assertTrue(sees("Colour: Classic 6")); shot("look2")
        press(KeyEvent.KEYCODE_BUTTON_B); press(KeyEvent.KEYCODE_BUTTON_START); assertTrue(sees("Retroid Pocket Classic"))
    }
}
