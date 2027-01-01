package com.shelf.launcher.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import android.graphics.Bitmap
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.PlayCalendar
import com.shelf.launcher.data.PlaytimeStore.Session
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onFirst
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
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
import java.io.File
import java.time.Duration
import java.util.Calendar

/** 930: the play calendar's page. `VOLTCAP_CALENDAR=1` also writes it to app/build/calendar930 (CLOUD RENDER, made-up play). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h540dp-land-hdpi")
internal class PlayCalendar930RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    @org.junit.Before fun warm() { Features.warmUiStores(); compose.mainClock.autoAdvance = false }

    private val names = listOf("Chrono Trigger" to "SNES", "Metroid Fusion" to "GBA", "Crash Bandicoot: Warped" to "PS1", "The Legend of Zelda: The Minish Cap" to "GBA", "Sonic the Hedgehog 2" to "GENESIS", "Golden Sun" to "GBA")
    private val games = names.map { (n, p) -> Game(n, p, 1, SourceType.ROM, romPath = "/r/$n.rom") }
    private fun at(y: Int, m: Int, d: Int, h: Int, min: Int = 0) = Calendar.getInstance().apply { clear(); set(y, m - 1, d, h, min) }.timeInMillis
    private val now = at(2026, 12, 23, 21)
    /** Made up: December with a run up to today, one in the middle, and some days off. */
    private fun made(): PlayCalendar.Book {
        val s = ArrayList<Session>()
        fun p(d: Int, g: Int, h: Int, min: Int, m: Int = 12) { s += Session(games[g].stableKey, at(2026, m, d, h), min * 60_000L) }
        p(20, 2, 19, 50, 11); p(28, 1, 20, 30, 11); p(29, 1, 20, 75, 11)
        p(2, 0, 18, 45); p(3, 0, 18, 95); p(4, 1, 20, 30); p(8, 2, 17, 150); p(9, 2, 17, 60); p(10, 3, 21, 40); p(11, 3, 20, 130); p(12, 4, 15, 20); p(12, 3, 18, 200)
        p(16, 5, 20, 35); p(19, 0, 19, 110); p(20, 0, 14, 240); p(20, 4, 20, 25); p(21, 1, 19, 60); p(22, 1, 19, 85); p(23, 3, 15, 65); p(23, 1, 17, 30); p(23, 3, 20, 25)
        return PlayCalendar.book(s, now)
    }
    private fun won(): Map<Long, List<PlayCalendar.Unlock>> = mapOf(PlayCalendar.dayOf(2026, 11, 23) to List(11) { PlayCalendar.Unlock(null, "No. $it") }, PlayCalendar.dayOf(2026, 11, 12) to List(2) { PlayCalendar.Unlock(null, null) })
    private var closed = 0; private val opened = ArrayList<String>()

    private fun show(book: PlayCalendar.Book = made(), theme: AppTheme = AppTheme.EMBER) {
        compose.setContent { ShelfLauncherTheme(appTheme = theme) { Box(Modifier) {
            PlayCalendarScreen(games, { null }, onOpenGame = { opened += it.name }, onDismiss = { closed++ }, given = book, unlocksGiven = won())
        } } }
        frames(30)
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        compose.runOnUiThread { first(window())!!.let { it.isFocusable = true; it.requestFocusFromTouch(); it.dispatchWindowFocusChanged(true) } }
        frames(10)
    }
    private fun first(v: android.view.View): android.view.View? = if (v.javaClass.simpleName == "AndroidComposeView") v else (v as? android.view.ViewGroup)?.let { g -> (0 until g.childCount).firstNotNullOfOrNull { first(g.getChildAt(it)) } }
    private fun window() = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
    private fun press(code: Int) { for (a in intArrayOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) { val t = SystemClock.uptimeMillis(); compose.runOnUiThread { window().dispatchKeyEvent(KeyEvent(t, t, a, code, 0)) } }; frames(3) }
    private fun says(t: String) = compose.onAllNodes(hasText(t, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun shot(name: String) { if (System.getenv("VOLTCAP_CALENDAR") == null) return
        val f = listOf("app/build", "build").map(::File).first { it.exists() && it.parentFile?.let { p -> p.name != "x" } != false }.let { File(it, "calendar930/$name.png") }; f.parentFile!!.mkdirs()
        f.outputStream().use { hardwareShot(window()).compress(Bitmap.CompressFormat.PNG, 100, it) } }

    @Test fun theDayAndItsGames() {
        show(); shot("month")
        assertTrue("today's play", says("2 h")); assertTrue(says("5 days in a row")); assertTrue(says("From ")); assertTrue(says("2 times")); assertTrue(says("11 achievements"))
        press(KeyEvent.KEYCODE_DPAD_DOWN) // (the last week: on into the games)
        press(KeyEvent.KEYCODE_BUTTON_A); assertEquals(listOf("The Legend of Zelda: The Minish Cap"), opened)
        press(KeyEvent.KEYCODE_DPAD_DOWN); press(KeyEvent.KEYCODE_BUTTON_A); assertEquals("Metroid Fusion", opened.last()); shot("games")
        press(KeyEvent.KEYCODE_BUTTON_B); assertEquals("B first goes back to the month", 0, closed)
        press(KeyEvent.KEYCODE_DPAD_UP); assertTrue("a week before", says("16 December") || says("December 16")); assertTrue(says("Golden Sun"))
        press(KeyEvent.KEYCODE_DPAD_LEFT); assertTrue(says("Nothing played")); shot("empty")
        press(KeyEvent.KEYCODE_BUTTON_L1); assertTrue("the month before", says("November 2026")); shot("before")
        press(KeyEvent.KEYCODE_BUTTON_L1); assertTrue("no further than the first play", says("November 2026"))
        press(KeyEvent.KEYCODE_BUTTON_Y); assertTrue("today", says("December 2026")); press(KeyEvent.KEYCODE_DPAD_RIGHT); assertTrue("no day after today", says("Today"))
        press(KeyEvent.KEYCODE_BUTTON_B); assertEquals(1, closed)
    }

    @Test fun nothingPlayedYet() { show(PlayCalendar.book(emptyList(), now)); shot("none"); assertTrue(says("Nothing here yet")); assertTrue(says("No streak yet")); press(KeyEvent.KEYCODE_BUTTON_L1); assertTrue(says("December 2026")) }

    @Test fun beforeTheFirstPlayIsNotKnown() {
        val b = made(); val day = b.since!! - 1
        assertEquals("Not known", emptyDayWords(b, day, "20 November").first); assertEquals("Nothing played", emptyDayWords(b, b.since!! + 1, "").first)
        assertTrue(emptyDayWords(PlayCalendar.book(listOf(Session("a", now, 60_000)), now, full = true), day, "x").second.contains("newest"))
    }

    @Test @Config(qualifiers = "w640dp-h360dp-land-xhdpi") fun small() { show(); shot("small"); whole() }
    @Test @Config(qualifiers = "w480dp-h480dp-hdpi") fun square() { show(); shot("square"); whole() }
    @Test @Config(qualifiers = "w853dp-h480dp-land-hdpi", fontScale = 1.3f) fun flipLarge() { show(); shot("flip13"); whole() }
    @Test @Config(qualifiers = "w411dp-h860dp-port-hdpi") fun phone() { show(); shot("phone"); whole() }
    @Test fun lightTheme() { show(theme = AppTheme.values().first { it.name.contains("PAPER") || it.name.contains("LIGHT") }); shot("light") }

    /** Every day of the month is there with its number whole. */
    private fun whole() {
        for (d in listOf("1", "15", "31")) { val n = compose.onAllNodes(hasText(d), useUnmergedTree = true).fetchSemanticsNodes(); assertTrue("day $d", n.isNotEmpty()); n.forEach { assertEquals("day $d is cut", it.size.width.toFloat(), it.boundsInRoot.width, 1f); assertEquals("day $d is cut", it.size.height.toFloat(), it.boundsInRoot.height, 1f) } }
    }

    /** 938: a card that comes up again has its week at once (it came up grey and lit a moment later); another player's isn't shown for it. */
    @Test fun theWeekIsThereAtOnceTheSecondTime() {
        val seen = ArrayList<PlayCalendar.Book?>(); var on by androidx.compose.runtime.mutableStateOf(true)
        val before = com.shelf.launcher.data.Profiles.activeId.value
        try {
            compose.setContent { if (on) { val b = rememberPlayBook(); seen += b } }
            repeat(40) { if (seen.last() == null) { Thread.sleep(25); frames(2) } }
            org.junit.Assert.assertNotNull("read", seen.last())
            compose.runOnUiThread { on = false }; frames(3); seen.clear()
            compose.runOnUiThread { on = true }; frames(1)
            org.junit.Assert.assertNotNull("there in the first frame", seen.first())
            compose.runOnUiThread { on = false }; frames(3); seen.clear()
            compose.runOnUiThread { com.shelf.launcher.data.Profiles.activeId.value = before + 7; on = true }; frames(1)
            org.junit.Assert.assertNull("another player's", seen.first())
        } finally { com.shelf.launcher.data.Profiles.activeId.value = before }
    }

    @Test fun theCardInStats() {
        var host: android.view.View? = null
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView; ShelfLauncherTheme(appTheme = AppTheme.EMBER) { androidx.compose.foundation.layout.Column(Modifier) { CalendarCardOf(made()) { opened += "card" }; CalendarCardOf(PlayCalendar.book(emptyList(), now)) {} } } }
        frames(5)
        if (System.getenv("VOLTCAP_CALENDAR") != null) File(listOf("app/build", "build").map(::File).first { it.exists() }, "calendar930/card.png").outputStream().use { hardwareShot(host!!).compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(says("5 days in a row")); assertTrue(says("No streak yet")); assertFalse(opened.contains("card"))
    }

    /** The small ones: the home's part and the second screen's widget in its three sizes. */
    /** 936: this week's days on Timeline's lower page: the days in a row in words, at every text size whole, and a press opens the calendar. */
    @Test @Config(qualifiers = "w700dp-h760dp-hdpi") fun theWeekOnTheLowerScreen() {
        var host: android.view.View? = null
        CalendarDoor.ask = false
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView; ShelfLauncherTheme(appTheme = AppTheme.EMBER) {
            val look = lowerLookFor(com.shelf.launcher.data.HomeLayout.TIMELINE, resumed = false)
            androidx.compose.foundation.layout.Row(Modifier.background(androidx.compose.ui.graphics.Color(0xFF16161E)), androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(190.dp, 70.dp)) { androidx.compose.foundation.layout.Column { LowerWeek(look, made()) } }
                Box(Modifier.size(190.dp, 70.dp)) { androidx.compose.foundation.layout.Column { LowerWeek(look, PlayCalendar.book(emptyList(), now)) } }
            }
        } }
        frames(5)
        if (System.getenv("VOLTCAP_CALENDAR") != null) File(listOf("app/build", "build").map(::File).first { it.exists() }, "calendar930/week.png").also { it.parentFile!!.mkdirs() }.outputStream().use { hardwareShot(host!!).compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(says("5 days in a row")); assertTrue(says("The last seven days"))
        compose.onAllNodes(androidx.compose.ui.test.hasContentDescription("Play calendar")).onFirst().performClick(); frames(3)
        assertTrue("the press opens the calendar", CalendarDoor.ask)
        CalendarDoor.ask = false
    }

    @Test @Config(qualifiers = "w700dp-h760dp-hdpi") fun theSmallCards() {
        var host: android.view.View? = null
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView; ShelfLauncherTheme(appTheme = AppTheme.EMBER) { androidx.compose.foundation.layout.Column(Modifier, androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
            val back = Modifier.background(com.shelf.launcher.ui.theme.ShelfTheme.colors.surface)
            androidx.compose.foundation.layout.Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                Box(back.width(232.dp).padding(8.dp)) { HomeStreakPart({}, made()) }
                Box(back.size(290.dp, 112.dp)) { CalendarWidget(WidgetSize.COMPACT, {}, made()) }
            }
            androidx.compose.foundation.layout.Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                Box(back.size(400.dp, 190.dp)) { CalendarWidget(WidgetSize.NORMAL, {}, made()) }
                Box(back.size(250.dp, 190.dp)) { CalendarWidget(WidgetSize.NORMAL, {}, made()) }
            }
            Box(back.size(600.dp, 300.dp)) { CalendarWidget(WidgetSize.EXPANDED, { opened += "widget" }, made()) }
        } } }
        frames(10)
        if (System.getenv("VOLTCAP_CALENDAR") != null) File(listOf("app/build", "build").map(::File).first { it.exists() }, "calendar930/cards.png").also { it.parentFile!!.mkdirs() }.outputStream().use { hardwareShot(host!!).compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertEquals(5, compose.onAllNodes(hasText("5 days in a row"), useUnmergedTree = true).fetchSemanticsNodes().size)
    }
}
