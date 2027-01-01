package com.shelf.launcher.ui

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.graphics.Bitmap
import android.view.View
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.shelf.launcher.data.GameClients
import com.shelf.launcher.data.LaunchOutcome
import com.shelf.launcher.data.PinnedShortcuts
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.SteamAppIds
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** 931: a PS5 game out of PXPlay's widget: added once, a game like any other, started by pressing the widget. The widget here is made up (INJECTED). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w853dp-h480dp-land-xhdpi")
class WidgetGames931RoboTest {
    private val compose = createEmptyComposeRule()
    @get:Rule val rules: org.junit.rules.RuleChain = org.junit.rules.RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val app get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val provider = ComponentName(GameClients.PXPLAY, GameClients.PXPLAY + ".GameWidget")

    private fun manager() = shadowOf(AppWidgetManager.getInstance(app))

    @Before fun pxplay() {
        app.getSharedPreferences("pinned_shortcuts", Context.MODE_PRIVATE).edit().clear().commit()
        shadowOf(app.packageManager).installPackage(PackageInfo().apply { packageName = GameClients.PXPLAY; applicationInfo = ApplicationInfo().apply { packageName = GameClients.PXPLAY; name = "PXPlay"; nonLocalizedLabel = "PXPlay" } })
    }

    @org.junit.After fun tidy() { PinnedShortcuts.drawnFor = null }

    private fun offer(vararg names: String) {
        val list = names.map { n -> AppWidgetProviderInfo().apply { provider = ComponentName(GameClients.PXPLAY, GameClients.PXPLAY + "." + n); minWidth = 300; minHeight = 120; @Suppress("DEPRECATION") label = n
            runCatching { AppWidgetProviderInfo::class.java.getDeclaredField("providerInfo").apply { isAccessible = true }.set(this, android.content.pm.ActivityInfo().apply { packageName = GameClients.PXPLAY; name = n; nonLocalizedLabel = n; applicationInfo = ApplicationInfo().apply { packageName = GameClients.PXPLAY } }) } } }
        list.forEach { manager().addInstalledProvider(it) }
        manager().setAllowedToBindAppWidgets(true)
        shadowOf(AppWidgets.host(app)).setAppWidgetIdToAllocate(17)
    }

    private fun fill(id: Int, title: String) {
        val tap = PendingIntent.getActivity(app, 7, Intent("px.START").putExtra("title", title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_IMMUTABLE)
        val drawn = RemoteViews(app.packageName, android.R.layout.simple_list_item_1).apply { setTextViewText(android.R.id.text1, title); setOnClickPendingIntent(android.R.id.text1, tap) }
        PinnedShortcuts.drawnFor = { v, w -> if (w == id) v.addView(drawn.apply(app, v)) }
    }

    @Test fun savedGamesOfBeforeAreReadAsTheyWere() {
        app.getSharedPreferences("pinned_shortcuts", Context.MODE_PRIVATE).edit().putString("list", "com.droiddeck.launcher\t620\tPortal 2\norg.some\tabc\tThing").commit()
        val l = PinnedShortcuts.load(app)
        assertEquals(listOf("shortcut:com.droiddeck.launcher/620", "shortcut:org.some/abc"), l.map { it.key })
        assertEquals("Steam", PinnedShortcuts.games(app)[0].platform)
        PinnedShortcuts.add(app, PinnedShortcuts.widgetEntry(GameClients.PXPLAY, "1942", 5, "PS4"))
        val raw = app.getSharedPreferences("pinned_shortcuts", Context.MODE_PRIVATE).getString("list", "")!!.lines()
        assertEquals("the old lines stay as they were", listOf("com.droiddeck.launcher\t620\tPortal 2", "org.some\tabc\tThing"), raw.take(2))
        val g = PinnedShortcuts.games(app).last()
        assertEquals("PS4", g.platform); assertEquals(SourceType.ROM, g.sourceType); assertTrue(PinnedShortcuts.isShortcut(g))
        assertEquals(GameClients.PXPLAY, PinnedShortcuts.packageOf(g))
        assertNull("a number in a name is no Steam AppID", SteamAppIds.fromHandover(g))
        PinnedShortcuts.remove(app, g.stableKey)
        assertEquals(2, PinnedShortcuts.load(app).size)
    }

    private fun isolated(on: Boolean?) = com.shelf.launcher.data.QaVariant::class.java.getDeclaredField("known").apply { isAccessible = true }.set(com.shelf.launcher.data.QaVariant, on)

    /** 934 (D1000): Play in the isolated QA app starts nothing and writes down the key it would have pressed. */
    @Test fun theBlockedStartSaysWhatItWouldPress() {
        offer("GameWidget"); fill(17, "Astro Bot")
        val id = AppWidgets.host(app).allocateAppWidgetId()
        AppWidgetManager.getInstance(app).bindAppWidgetIdIfAllowed(id, ComponentName(GameClients.PXPLAY, GameClients.PXPLAY + ".GameWidget")); fill(id, "Astro Bot")
        PinnedShortcuts.add(app, PinnedShortcuts.widgetEntry(GameClients.PXPLAY, "Astro Bot", id, "PS5"))
        val g = PinnedShortcuts.games(app).single()
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("sd") // (the view model asks for the storage at its start)
        val vm = com.shelf.launcher.LauncherViewModel(app)
        fun planned() = org.robolectric.shadows.ShadowLog.getLogs().mapNotNull { it.msg }.filter { "LAUNCH planned" in it }
        while (shadowOf(app).nextStartedActivity != null) Unit
        try {
            isolated(true); org.robolectric.shadows.ShadowLog.clear(); vm.launch(g)
            assertTrue("${planned()}", planned().any { it.startsWith("LAUNCH planned widget ${GameClients.PXPLAY} key=") && "key=none" !in it })
            assertNull("nothing starts", shadowOf(app).nextStartedActivity)
            isolated(false); org.robolectric.shadows.ShadowLog.clear(); vm.logPlannedLaunch(g)
            assertTrue("only in the QA app", planned().isEmpty()); assertNull(shadowOf(app).nextStartedActivity)
        } finally { isolated(null) }
    }

    /** 934 (D1001): a widget its app hasn't drawn into is asked for again a few times; one with something in it is left alone. */
    @Test fun anEmptyWidgetIsAskedForAgain() {
        val box = FrameLayout(app); val word = TextView(app); box.addView(word)
        box.layout(0, 0, 200, 100); word.layout(0, 0, 100, 40)
        assertFalse(widgetShows(box)); word.text = "12:45"; assertTrue(widgetShows(box))
        word.layout(0, 0, 0, 0); assertFalse("a clock told no size", widgetShows(box))
        offer("GameWidget")
        fun views(filled: Boolean): Int {
            val id = AppWidgets.host(app).allocateAppWidgetId()
            AppWidgetManager.getInstance(app).bindAppWidgetIdIfAllowed(id, ComponentName(GameClients.PXPLAY, GameClients.PXPLAY + ".GameWidget"))
            val seen = HashSet<Int>()
            fun find(v: View): android.appwidget.AppWidgetHostView? = v as? android.appwidget.AppWidgetHostView ?: (v as? android.view.ViewGroup)?.let { g -> (0 until g.childCount).firstNotNullOfOrNull { find(g.getChildAt(it)) } }
            ActivityScenario.launch(androidx.activity.ComponentActivity::class.java).use { s ->
                s.onActivity { a -> a.setContentView(androidx.compose.ui.platform.ComposeView(a).apply { setContent { AppWidgetView(id) } }) }
                repeat(40) {
                    compose.mainClock.advanceTimeBy(500); shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(500))
                    s.onActivity { a -> find(a.window.decorView)?.let { v ->
                        if (filled && v.childCount == 0) v.addView(TextView(app).apply { text = "12:45"; layout(0, 0, 100, 40) })
                        seen += System.identityHashCode(v)
                    } }
                }
            }
            return seen.size
        }
        assertEquals("three more tries", 4, views(false)); assertEquals(1, views(true))
    }

    @Test fun theLargestKeyIsPressedAndTheNameIsRead() {
        val root = FrameLayout(app)
        fun text(t: String, size: Float, w: Int, h: Int, key: Boolean) = TextView(app).apply { text = t; textSize = size; layout(0, 0, w, h); if (key) setOnClickListener { } }.also { root.addView(it) }
        root.layout(0, 0, 300, 120)
        text("Wake up", 30f, 60, 30, true); val big = text("Astro Bot", 20f, 280, 80, true); text("PXPlay", 12f, 50, 20, false); text("12:45", 40f, 50, 20, false); text("PS5-Wohnzimmer", 10f, 50, 20, false)
        assertSame(big, PinnedShortcuts.widgetKey(root))
        assertEquals(listOf("Astro Bot", "PS5-Wohnzimmer"), PinnedShortcuts.widgetWords(root, "PXPlay"))
        big.visibility = View.GONE
        assertEquals("Wake up", (PinnedShortcuts.widgetKey(root) as TextView).text)
    }

    @Test fun addedFromVoltcapAndStartedByItsOwnKey() {
        offer("GameWidget")
        ActivityScenario.launch<PinShortcutActivity>(Intent(app, PinShortcutActivity::class.java).putExtra("voltcap_game_from", GameClients.PXPLAY)).use { s ->
            var id = 0
            s.onActivity { a -> id = PinShortcutActivity::class.java.getDeclaredField("widget").apply { isAccessible = true }.getInt(a) }
            assertTrue(id != 0)
            fill(id, "God of War Ragnarök")
            shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(4))
            compose.waitForIdle()
            compose.onNode(hasText("Is this the game?")).assertExists()
            shot(s, "name")
            compose.onNode(hasText("Add")).performClick()
            compose.waitForIdle()
            val g = PinnedShortcuts.games(app).single()
            assertEquals("God of War Ragnarök", g.name); assertEquals("PS5", g.platform)
            while (shadowOf(app).nextStartedActivity != null) Unit
            assertEquals(LaunchOutcome.Launched, PinnedShortcuts.launch(app, g, null))
            val started = shadowOf(app).nextStartedActivity
            assertEquals("px.START", started.action); assertEquals("God of War Ragnarök", started.getStringExtra("title"))
        }
    }

    @Test fun nothingIsLeftAfterCancelAndAWidgetThatIsGoneSaysSo() {
        offer("GameWidget")
        var id = 0
        ActivityScenario.launch<PinShortcutActivity>(Intent(app, PinShortcutActivity::class.java).putExtra("voltcap_game_from", GameClients.PXPLAY)).use { s ->
            s.onActivity { a -> id = PinShortcutActivity::class.java.getDeclaredField("widget").apply { isAccessible = true }.getInt(a) }
            shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(4)); compose.waitForIdle()
            compose.onNode(hasText("Which game is it?")).assertExists() // (the widget says nothing: the name is typed)
            compose.onNode(hasText("Cancel")).performClick()
        }
        assertTrue(PinnedShortcuts.games(app).isEmpty())
        PinnedShortcuts.add(app, PinnedShortcuts.widgetEntry(GameClients.PXPLAY, "Returnal", 4242, "PS5"))
        val out = PinnedShortcuts.launch(app, PinnedShortcuts.games(app).single(), null)
        assertTrue("$out", out is LaunchOutcome.Error)
    }

    @Test fun anOlderPxplaySaysWhatIsMissing() {
        ActivityScenario.launch<PinShortcutActivity>(Intent(app, PinShortcutActivity::class.java).putExtra("voltcap_game_from", GameClients.PXPLAY)).use { s ->
            compose.waitForIdle()
            compose.onNode(hasText("They come with PXPlay 9", substring = true)).assertExists()
            shot(s, "none")
        }
    }

    private fun shot(s: ActivityScenario<PinShortcutActivity>, name: String) {
        if (System.getenv("VOLTCAP_PXPLAY") == null) return
        s.onActivity { a -> File(listOf("app/build", "build").map(::File).first { it.exists() }, "pxplay931/$name.png").also { it.parentFile!!.mkdirs() }.outputStream().use { hardwareShot(a.window.decorView).compress(Bitmap.CompressFormat.PNG, 100, it) } }
    }
}
