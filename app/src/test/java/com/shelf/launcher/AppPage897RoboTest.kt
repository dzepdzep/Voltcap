package com.shelf.launcher

import android.app.Application
import android.os.Looper
import android.view.Display
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.ScreenLayouts
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.CompanionActivity
import com.shelf.launcher.ui.CompanionBridge
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDisplayManager
import java.time.Duration

/** 897 (D920, owner: "why does the bottom screen of Voltcap sometimes close when opening certain apps"): an ordinary app leaves Voltcap's page on the other screen. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w790dp-h444dp-land-xhdpi", shadows = [com.shelf.launcher.ui.AllFiles848::class])
class AppPage897RoboTest {
    private val app get() = RuntimeEnvironment.getApplication() as Application
    private val video = Game("Video app", "App", 0, SourceType.APP, packageName = "com.example.video")
    private lateinit var vm: LauncherViewModel

    // (Unit tests run as the QA app, which opens nothing; here the simulated Android only writes down what would open.)
    private val qa = com.shelf.launcher.data.QaVariant::class.java.getDeclaredField("known").apply { isAccessible = true }
    private var was: Any? = null

    @Before fun start() {
        was = qa.get(com.shelf.launcher.data.QaVariant); qa.set(com.shelf.launcher.data.QaVariant, false)
        Features.secondStaysWithApps.value = true
        val pm = shadowOf(app.packageManager)
        for (p in listOf("com.example.video", "com.example.other")) {
            val c = android.content.ComponentName(p, "$p.Main")
            pm.addActivityIfNotPresent(c)
            pm.addIntentFilterForActivity(c, android.content.IntentFilter(android.content.Intent.ACTION_MAIN).apply { addCategory(android.content.Intent.CATEGORY_LAUNCHER) })
        }
        vm = LauncherViewModel(app)
        CompanionBridge.vm = java.lang.ref.WeakReference(vm)
        vm.onLauncherResumed()
        started()
    }
    @After fun end() { qa.set(com.shelf.launcher.data.QaVariant, was); Features.secondStaysWithApps.value = true; CompanionActivity.closeAll(); CompanionBridge.vm = null }

    private fun started(): List<Pair<String, Int>> = generateSequence { shadowOf(app).nextStartedActivityForResult }.map {
        (it.intent.component?.className ?: it.intent.`package`.orEmpty()) to (it.options?.getInt("android.activity.launchDisplayId", -1) ?: -1)
    }.toList()
    private fun later(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    @Test fun anAppLeavesVoltcapsPageOnTheOtherScreen() {
        val second = ShadowDisplayManager.addDisplay("w620dp-h516dp-land-xhdpi")
        vm.launchApp(video)
        val first = started()
        assertEquals("the page goes first: the app must be the last one started, it gets the controller", listOf(CompanionActivity::class.java.name to second), first)
        later(400)
        assertEquals(listOf("com.example.video.Main" to Display.DEFAULT_DISPLAY), started())
    }

    @Test fun switchedOffOrWithOneScreenOnlyTheAppStarts() {
        vm.launchApp(video)
        assertEquals("one screen", 1, started().size)
        ShadowDisplayManager.addDisplay("w620dp-h516dp-land-xhdpi")
        Features.secondStaysWithApps.value = false
        vm.launchApp(video); later(400)
        assertEquals("com.example.video.Main", started().single().first)
    }

    @Test fun whichAppsGetThePage() {
        fun k(on: Boolean = true, use: Boolean = true, safe: Boolean = false, there: Boolean = true, second: Boolean = false, emu: Boolean = false) =
            ScreenLayouts.keepsPageBesideApp(on, use, safe, there, second, emu)
        assertTrue(k())
        assertFalse(k(on = false)); assertFalse(k(use = false)); assertFalse(k(safe = true)); assertFalse(k(there = false))
        assertFalse("the app has that screen itself", k(second = true)); assertFalse("emulators may draw on both", k(emu = true))
    }

    /** The page itself: built, without the timer, dimmed when nobody touches it, lit by the first touch (which presses nothing), gone when Voltcap is back. */
    @Test fun thePageDimsWakesAndCloses() {
        val after = Features.secondDimAfter.value
        Features.secondDimAfter.value = 30
        try {
            val i = android.content.Intent(app, CompanionActivity::class.java).putExtra("mode", CompanionActivity.MODE_INFO).putExtra("title", "Video app").putExtra("beside_app", true)
            val c = Robolectric.buildActivity(CompanionActivity::class.java, i).setup()
            val a = c.get()
            assertTrue(CompanionActivity.isOpen()); assertFalse(a.isFinishing)
            val dim = CompanionActivity::class.java.getDeclaredField("dim").apply { isAccessible = true }.get(a) as com.shelf.launcher.ui.PageDim
            later(29_000); assertFalse(dim.dimmed)
            later(2_000); assertTrue("unused for 30 s", dim.dimmed)
            fun touch(action: Int) = android.view.MotionEvent.obtain(0, 0, action, 40f, 40f, 0).let { a.dispatchTouchEvent(it); it.recycle() }
            touch(android.view.MotionEvent.ACTION_DOWN); assertTrue("the layer takes the waking touch", dim.dimmed)
            touch(android.view.MotionEvent.ACTION_UP); assertFalse(dim.dimmed)
            c.pause().stop(); later(60_000); assertFalse("nothing runs once it is covered", dim.dimmed)
            CompanionActivity.closeAll(); assertTrue(a.isFinishing); assertFalse(CompanionActivity.isOpen())
        } finally { Features.secondDimAfter.value = after }
    }

    @Test fun backFromAnAppAtOnceStillClosesThePage() {
        ShadowDisplayManager.addDisplay("w620dp-h516dp-land-xhdpi")
        vm.launchApp(video); later(400); started()
        val i = android.content.Intent(app, CompanionActivity::class.java).putExtra("beside_app", true)
        val a = Robolectric.buildActivity(CompanionActivity::class.java, i).setup().get()
        vm.onLauncherPaused(); vm.onLauncherResumed()
        assertFalse(a.isFinishing)
        Thread.sleep(3_100); later(3_200)
        assertTrue(a.isFinishing)
    }

    @Test fun withoutVoltcapBehindItThePageGoes() {
        CompanionBridge.vm = null
        val i = android.content.Intent(app, CompanionActivity::class.java).putExtra("beside_app", true)
        assertTrue(Robolectric.buildActivity(CompanionActivity::class.java, i).create().get().isFinishing)
        assertNull(CompanionBridge.vm)
    }

    /** VOLTCAP_SHOT897=1: the page as it stands beside an app, on a lower screen's size (app/build/app897). CLOUD RENDER - never hardware evidence. */
    @Test @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE) @Config(qualifiers = "w620dp-h516dp-land-xhdpi")
    fun pictures() {
        org.junit.Assume.assumeTrue(System.getenv("VOLTCAP_SHOT897") != null)
        val art = java.io.File("build/realart")
        val g = Game("Chrono Trigger", "SNES", 0, SourceType.ROM, romPath = "/r/ct.sfc")
        @Suppress("UNCHECKED_CAST")
        val flow = LauncherViewModel::class.java.getDeclaredField("_uiState").apply { isAccessible = true }.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>
        for (page in listOf(com.shelf.launcher.data.SecondPage.ART, com.shelf.launcher.data.SecondPage.ART, com.shelf.launcher.data.SecondPage.DETAILS, com.shelf.launcher.data.SecondPage.MUSIC, com.shelf.launcher.data.SecondPage.WIDGETS,
            com.shelf.launcher.data.SecondPage.LIBRARY, com.shelf.launcher.data.SecondPage.WALL))
        for (look in Features.SecondLook.values()) for (key in listOf(g.stableKey, "")) {
            Features.secondLook.value = look
            val more = listOf("GBA", "PS1", "N64", "PSP").map { Game("A $it game", it, 0, SourceType.ROM, romPath = "/r/$it.rom") } // (906: the Games and Wall pages)
            flow.value = flow.value.copy(games = listOf(g) + more, appearance = flow.value.appearance.copy(secondPage = page),
                artOverrides = mapOf(g.stableKey to com.shelf.launcher.data.ArtOverride(cover = java.io.File(art, "box_Chrono_Trigger.png").absolutePath, hero = java.io.File(art, "sna_Chrono_Trigger.png").absolutePath)))
            val i = android.content.Intent(app, CompanionActivity::class.java).putExtra("mode", "info").putExtra("title", "Video app").putExtra("game_key", key).putExtra("beside_app", true)
            val a = Robolectric.buildActivity(CompanionActivity::class.java, i).setup()
            repeat(12) { Thread.sleep(40); later(150) }
            val v = a.get().window.decorView
            val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
            java.io.File("build/app897").apply { mkdirs() }.resolve("${page}_${look}_${if (key.isEmpty()) "NOGAME" else "GAME"}.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            a.pause().stop().destroy()
        }
    }

    /** VOLTCAP_SHOT898=1: the same screen beside a game: its start, a page, an unlock, the readings, and the plain card (app/build/game898). CLOUD RENDER. */
    @Test @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE) @Config(qualifiers = "w620dp-h516dp-land-xhdpi")
    fun gamePictures() {
        org.junit.Assume.assumeTrue(System.getenv("VOLTCAP_SHOT898") != null)
        val art = java.io.File("build/realart"); val part = java.io.File("build/partart")
        val g = Game("Castlevania: Symphony of the Night", "PS1", 0, SourceType.ROM, romPath = "/r/ct.sfc", raGameId = 7)
        val box = java.io.File(art, "box_Castlevania_-_Symphony_of_the_Night.png").absolutePath
        val shot = java.io.File(art, "sna_Castlevania_-_Symphony_of_the_Night.png").absolutePath
        @Suppress("UNCHECKED_CAST")
        val flow = LauncherViewModel::class.java.getDeclaredField("_uiState").apply { isAccessible = true }.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>
        for ((name, theme, font) in listOf(Triple("dark", com.shelf.launcher.ui.theme.AppTheme.EMBER, 1f), Triple("light", com.shelf.launcher.ui.theme.AppTheme.LOBBY, 1f), Triple("large", com.shelf.launcher.ui.theme.AppTheme.EMBER, 1.6f)))
        for (what in listOf("start", "startnologo", "page", "unlock", "card")) {
            RuntimeEnvironment.setFontScale(font)
            com.shelf.launcher.data.ThemeStore(app).save(theme)
            flow.value = flow.value.copy(games = listOf(g), appTheme = theme, raProgress = mapOf(g.stableKey to com.shelf.launcher.data.RaGameProgress(NumPossibleAchievements = 24, NumAchieved = 9)),
                artOverrides = mapOf(g.stableKey to com.shelf.launcher.data.ArtOverride(cover = box, hero = shot, logo = if (what == "start") java.io.File(part, "logo_Chrono_Trigger.png").absolutePath else null)))
            val i = android.content.Intent(app, CompanionActivity::class.java).putExtra("mode", "info").putExtra("title", g.name).putExtra("platform", "PS1")
                .putExtra("cover", box).putExtra("hero", shot).putExtra("playtime", 9_900_000L).putExtra("ra_earned", 9).putExtra("ra_possible", 24).putExtra("game_screen", "main screen")
                .putExtra("started", System.currentTimeMillis() - 754_000L).putExtra("game_key", if (what == "card") "" else g.stableKey)
            val a = Robolectric.buildActivity(CompanionActivity::class.java, i).setup()
            fun run(n: Int) = repeat(n) { Thread.sleep(30); later(100) }
            run(12)
            if (what == "page") { Thread.sleep(7_300); run(20) } // (the logo leaves after 7 s of real time)
            if (what == "unlock") {
                CompanionBridge.unlocked(com.shelf.launcher.data.RaRecentAchievement(AchievementID = 1, Title = "Dawn of the Forgotten Moon", Description = "Beat the last guardian of the clock tower without being hit, on a night with a full moon",
                    Points = 25, HardcoreMode = 1, Type = "win_condition", GameID = 7, GameTitle = g.name, BadgeName = "12345"))
                run(12)
            }
            val v = a.get().window.decorView
            val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
            java.io.File("build/game898").apply { mkdirs() }.resolve("${name}_$what.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            a.pause().stop().destroy()
        }
    }
}
