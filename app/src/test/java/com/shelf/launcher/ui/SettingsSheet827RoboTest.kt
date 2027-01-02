package com.shelf.launcher.ui

import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import android.os.Looper
import android.view.KeyEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.AchievementBadgeMode
import com.shelf.launcher.ArtConnectionState
import com.shelf.launcher.RaConnectionState
import com.shelf.launcher.data.*
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 827 (owner: "settings need a lot of polishing"): the real Settings window, every section and sub-page, as pictures to look at.
 * Off unless asked for: VOLTCAP_SETTINGS=ALL (or "Home,Theme"), VOLTCAP_SETTINGS_SIZE="960x2600" (dp; tall = the whole page),
 * VOLTCAP_SETTINGS_FONT=1.3, VOLTCAP_SETTINGS_OPEN=1 (every group open). CLOUD RENDER, written to app/build/settings827.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h2600dp-port-mdpi")
class SettingsSheet827RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    @org.junit.After fun simpleAgain() { Features.settingsAll.value = false }
    private var page by mutableStateOf<Pair<String, String?>?>(null)

    /** The real window, on [page]. */
    private fun show() {
        Features.settingsAll.value = System.getenv("VOLTCAP_SETTINGS_SIMPLE") == null // (900: these tests walk every page there is)
        var look by mutableStateOf(AppearanceSettings())
        val games = (0 until 24).map { i -> Game("Sample Game ${i + 1}", listOf("PS1", "SNES", "GBA", "PSP")[i % 4], 1, SourceType.ROM, romPath = "/r/$i.bin") }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.entries.firstOrNull { it.name == System.getenv("VOLTCAP_DIALOGS_THEME") } ?: com.shelf.launcher.ui.theme.AppTheme.EMBER) {
                val p = page
                if (p != null) androidx.compose.runtime.key(p) {
                    SettingsDialog(
                        currentTheme = com.shelf.launcher.ui.theme.AppTheme.values().first(), badgeMode = AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                        steamGridDbState = ArtConnectionState.values().first(), raState = RaConnectionState.values().first(), raUsername = null,
                        igdbConnected = false, tgdbConnected = false, screenScraperConnected = false, artSource = ArtSource.values().first(), metadataSource = MetadataSource.values().first(),
                        scrapeDone = 0, scrapeTotal = 0, isMatchingAchievements = false, onSelectTheme = {}, onSetBadgeMode = {}, onToggleBadgePlacement = {},
                        screensaver = ScreensaverSettings(), onScreensaverChange = {}, onPreviewScreensaver = {}, artStorage = ArtStorageSettings(), artStorageUsedBytes = 0, artStorageMissing = 0,
                        artSaveDone = 0, artSaveTotal = 0, onSaveAllArt = {}, onCancelArtSave = {}, onClearSavedArt = {}, onArtStorageChange = {}, onClearAchievementData = {},
                        appearance = look, onAppearanceChange = { look = it }, hasSecondScreen = false, raProfile = null, raProfileStats = RaProfileStats(), raCompletion = emptyList(), raRecent = emptyList(),
                        onOpenProfile = {}, libraryApps = LibraryAppsSettings(), onOpenAppsLibrary = {}, onAppsAlwaysUseIcons = {}, categories = CategorySettings(), onMoveCategory = { _, _ -> },
                        onToggleCategoryHidden = {}, onResetCategories = {}, onOpenRomLibrary = {}, onOpenSteamGames = {}, onOpenShortcuts = {}, onOpenSteamGridDb = {}, onOpenRetroAchievements = {},
                        onOpenIgdb = {}, onOpenTgdb = {}, onOpenScreenScraper = {}, onSelectMetadataSource = {}, onSelectArtSource = {}, onOpenEmulators = {}, onScrapeMissing = {}, onRescrapeAll = {},
                        onCancelScrape = {}, onAutoMatchAchievements = {}, onRehashAchievements = {}, games = games, libraryPlatforms = listOf("PS1", "SNES", "GBA", "PSP"), romRoot = "/roms",
                        onDismiss = {}, initialCategory = p.first
                    )
                }
            }
        }
        frames(5)
    }

    private fun open(section: String, sub: String?) { prepareSettingsJump(section, sub, null); compose.runOnUiThread { page = section to sub }; frames(45) }
    private fun label(n: SemanticsNode): String {
        val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } ?: ""
        return t.ifBlank { n.children.joinToString(" ") { label(it) }.trim() }
    }
    private fun focused() = compose.onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).joinToString { label(it) }
    private fun key(code: Int) {
        val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()
        compose.runOnUiThread { d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)) }; frames(1)
        compose.runOnUiThread { d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)) }; frames(8)
    }
    /** The window's Compose view takes view focus out of touch mode, as a controller's first key does on the handheld (486's way). */
    private fun controllerFocus() {
        compose.runOnUiThread {
            fun firstCompose(v: android.view.View): android.view.View? = when (v) {
                is androidx.compose.ui.platform.ViewRootForTest -> v
                is android.view.ViewGroup -> (0 until v.childCount).firstNotNullOfOrNull { firstCompose(v.getChildAt(it)) }
                else -> null
            }
            val cv = firstCompose(org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView)!!
            cv.isFocusable = true; cv.requestFocusFromTouch(); cv.dispatchWindowFocusChanged(true)
        }
        frames(4)
    }
    /** Every place DOWN stops at on the open page: from the search box to the section's entry, RIGHT into the page, then down. */
    private fun walkDown(): List<String> {
        controllerFocus()
        key(KeyEvent.KEYCODE_DPAD_DOWN); key(KeyEvent.KEYCODE_DPAD_RIGHT)
        val out = arrayListOf(focused())
        repeat(30) { key(KeyEvent.KEYCODE_DPAD_DOWN); val f = focused(); if (f == out.last() || f == out[0]) return out; out.add(f) }
        return out
    }

    /** (Owner: "tidied up in the right categories - achievements should show Steam achievements settings as well".) */
    @Test @Config(qualifiers = "w640dp-h480dp-land-mdpi") fun theMovedSettingsAreWhereYouLookAndTheControllerReachesThem() {
        org.junit.Assume.assumeTrue("every group open: the lists are longer than the walk", System.getenv("VOLTCAP_SETTINGS_OPEN") == null)
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        show()
        val want = listOf(
            Triple("Achievements", null, listOf("RetroAchievements & Steam", "Matching achievements", "Achievements over a game", "Flash the lights on an unlock")),
            Triple("Achievements", ACH_SOURCES, listOf("RetroAchievements Achievements for your console games", "Use a Web API key (optional)")),
            Triple("Achievements", "Achievement views", listOf("Badges")),
            Triple("Library", null, listOf("ROM folders", "Smart Continue & Living Library")),
            Triple("Device", null, listOf("Home app", "Notifications")),
            Triple("Controls", null, listOf("Hotkeys", "Phone remote")),
        )
        val missed = ArrayList<String>()
        for ((section, sub, stops) in want) {
            open(section, sub)
            val seen = walkDown()
            println("WALK827 $section/$sub: $seen")
            for (s in stops) if (seen.none { it.startsWith(s) || s in it.split(", ") }) missed.add("$section/$sub: $s")
        }
        assertTrue("DOWN never reached: $missed", missed.isEmpty())
    }

    /**
     * 851 (D744, Flip 2): a page opened with a finger - the first ▼ after it lights the page's own first setting; it went to "Home", the top of the
     * side list, or nowhere.
     */
    @Test @Config(qualifiers = "w853dp-h480dp-land-mdpi") fun afterATouchTheFirstPressIsOnThePage() {
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        show()
        for (section in listOf("Achievements", "Library", "Device")) {
            open(section, null); controllerFocus()
            val d = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
            compose.runOnUiThread { clearComposeFocus(d) }
            val t = android.os.SystemClock.uptimeMillis()
            // (on the section's own row in the side list, as a finger opens it)
            val b = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("row") { it.config.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick) && label(it).trim() == section }).fetchSemanticsNodes().first().boundsInRoot
            for (a in listOf(android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_UP)) {
                compose.runOnUiThread { android.view.MotionEvent.obtain(t, t + a * 50L, a, b.center.x, b.center.y, 0).let { e -> d.dispatchTouchEvent(e); e.recycle() } }; frames(4)
            }
            frames(20)
            key(KeyEvent.KEYCODE_DPAD_DOWN); frames(10)
            val lit = focused()
            assertTrue("$section: the first press lit '$lit'", lit.isNotBlank() && lit.trim() !in SETTINGS_CATEGORY_NAMES && !lit.startsWith("Search"))
        }
    }
    /** 852 (D750, Android 12 and older: B comes as a key): with a setting lit the first B already goes back - 851's window took it to light itself. */
    @Test @Config(qualifiers = "w853dp-h480dp-land-mdpi", sdk = [31]) fun theFirstBackGoesBack() {
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        show(); open("Achievements", ACH_SOURCES); controllerFocus(); key(KeyEvent.KEYCODE_DPAD_DOWN); key(KeyEvent.KEYCODE_DPAD_RIGHT); key(KeyEvent.KEYCODE_DPAD_DOWN)
        val lit = focused(); assertTrue("nothing lit", lit.isNotBlank())
        fun onSubPage() = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("open page") { label(it).trim().let { l -> l.startsWith("\u2039") && l.endsWith(ACH_SOURCES) } }).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
        assertTrue(onSubPage())
        // (as the system hands it over: through the window's views, the dialog itself last)
        val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()
        for (a in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) compose.runOnUiThread {
            val e = KeyEvent(a, KeyEvent.KEYCODE_BACK); if (!d.window!!.decorView.dispatchKeyEvent(e)) e.dispatch(d, d.window!!.decorView.keyDispatcherState, d)
        }
        frames(30)
        assertTrue("one B with '$lit' lit did nothing", !onSubPage())
    }
    /** 852 (D750): why: a window that can always take the focus takes the B key of the control in it; one that can't while a control has it doesn't. */
    @Test @Config(sdk = [31]) fun aWindowThatTakesTheFocusSwallowsBack() {
        var guarded by mutableStateOf(false); var closed = 0
        compose.setContent { androidx.compose.runtime.key(guarded) { androidx.compose.ui.window.Dialog(onDismissRequest = { closed++ }) {
            val has = androidx.compose.runtime.remember { booleanArrayOf(false, false) }
            androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.onFocusChanged { has[0] = it.hasFocus; has[1] = it.isFocused }
                .focusProperties { canFocus = !guarded || !has[0] || has[1] }.focusable()) {
                Chip("OK", modifier = androidx.compose.ui.Modifier.initialFocus()) {}
            }
        } } }
        compose.mainClock.autoAdvance = false
        fun back(): Int {
            frames(30); controllerFocus(); frames(30); assertTrue("lit: ${focused()}", "OK" in focused())
            val d = org.robolectric.shadows.ShadowDialog.getLatestDialog(); closed = 0
            for (a in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) compose.runOnUiThread {
                val e = KeyEvent(a, KeyEvent.KEYCODE_BACK); if (!d.window!!.decorView.dispatchKeyEvent(e)) e.dispatch(d, d.window!!.decorView.keyDispatcherState, d)
            }
            frames(5); return closed
        }
        val open = back(); compose.runOnUiThread { guarded = true }; val shut = back()
        println("BACK852 always focusable: $open, guarded: $shut"); org.junit.Assert.assertEquals("0 then 1", 0 to 1, open to shut)
    }
    private fun clearComposeFocus(v: android.view.View) {
        if (v is androidx.compose.ui.platform.ViewRootForTest) (v as android.view.View).clearFocus()
        if (v is android.view.ViewGroup) for (i in 0 until v.childCount) clearComposeFocus(v.getChildAt(i))
    }

    /** 839 (owner: "tapping on settings sometimes doesn't open the subcategories"): a finger on every section, then on each of its sub-pages. */
    @Test @Config(qualifiers = "w853dp-h480dp-land-mdpi") fun aTapOpensEverySubPage() {
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        for (s in SETTINGS_CATEGORY_NAMES) prepareSettingsJump(s, null, null)
        show(); open("Home", null)
        // (Plain touches on the window: Compose's own test clicks write out the whole page as text each time, seconds each.)
        var last = ""
        fun hit(says: (String) -> Boolean): Boolean {
            val m = androidx.compose.ui.test.SemanticsMatcher("control") { it.config.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick) && says(label(it).trim()) }
            fun find() = compose.onAllNodes(m).fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull()
            var n = find() ?: return false
            var up = n.parent; while (up != null && !up.config.contains(androidx.compose.ui.semantics.SemanticsActions.ScrollBy)) up = up.parent
            val d = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
            if (up != null) {
                val by = n.positionInRoot.y + n.size.height / 2f - up.boundsInRoot.center.y
                if (kotlin.math.abs(by) > up.boundsInRoot.height * 0.35f) {
                    val scroll = up.config[androidx.compose.ui.semantics.SemanticsActions.ScrollBy].action!!
                    compose.runOnUiThread { scroll(0f, by) }; frames(70); n = find() ?: return false
                }
            }
            val b = n.boundsInRoot; val t = android.os.SystemClock.uptimeMillis()
            fun send(a: Int, at: Long) = compose.runOnUiThread { android.view.MotionEvent.obtain(t, at, a, b.center.x, b.center.y, 0).let { e -> d.dispatchTouchEvent(e); e.recycle() } }
            last = "${label(n).trim()} at $b in ${up?.boundsInRoot}"
            if (System.getenv("VOLTCAP_TAPLOG") != null) {
                val ax = up?.config?.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange)
                val v0 = ax?.value?.invoke(); val list = (0..12).map { if (it > 0) frames(4); ax?.value?.invoke() }
                println("TAPLOG $last scroll $v0 then $list")
            }
            send(android.view.MotionEvent.ACTION_DOWN, t); frames(3); send(android.view.MotionEvent.ACTION_UP, t + 50); return true
        }
        fun opened(sub: String) = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("open page") { label(it).trim().let { l -> l.startsWith("‹") && l.endsWith(sub) } }).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
        fun rows() = compose.onAllNodes(androidx.compose.ui.test.hasClickAction()).fetchSemanticsNodes(atLeastOneRootRequired = false).map { label(it).trim() }.filter { it.endsWith("›") || it.startsWith("‹") }
        // (942: on a busy machine a page's own background read ends in the middle of the change, and the change is drawn a few frames later -
        // once in 7725 tests on GitHub, with other tests beside it. A page that does not close still fails.)
        fun shut(sub: String) = repeat(40) { if (opened(sub)) { Thread.sleep(10); frames(2) } }
        val bad = ArrayList<String>(); var taps = 0
        // (backwards and forwards: a section is come to from both sides)
        for ((k, s) in (SETTINGS_CATEGORY_NAMES.drop(1) + SETTINGS_CATEGORY_NAMES.reversed().drop(1)).withIndex()) {
            val back = k >= SETTINGS_CATEGORY_NAMES.size - 1
            // (947: a small section is a row on the page it belongs to)
            val door = SettingsLevel.doorOf(s)
            if (!hit { it == (door?.on ?: s) }) { bad += "$s: no such section"; continue }
            frames(45)
            if (door != null) {
                if (!hit { it.startsWith(door.name) && it.endsWith("›") }) { bad += "$s: no row on ${door.on} among ${rows()}"; continue }
                taps++; frames(45)
                if (!opened(door.page ?: door.name)) { bad += "$s: its row didn't open it ($last), the page has ${rows()}"; continue }
            }
            for (sub in SettingsIndex.all.filter { it.section == s }.mapNotNull { it.subpage }.distinct().filter { it != door?.page }.let { if (back) it.take(1) else it }) {
                if (!hit { it.startsWith(sub) && it.endsWith("›") }) { bad += "$s/$sub: no row among ${rows()}"; continue }
                taps++; frames(8)
                if (!opened(sub)) bad += "$s/$sub: the tap didn't open it ($last), the page has ${rows()}"
                else { compose.runOnUiThread { org.robolectric.shadows.ShadowDialog.getLatestDialog().onBackPressed() }; frames(8); shut(sub); if (opened(sub)) bad += "$s/$sub: back didn't close it" }
                if (!opened(sub).not()) prepareSettingsJump(s, null, null)
            }
        }
        java.io.File("build/taps839.txt").writeText("$taps taps\n" + bad.joinToString("\n"))
        println("settings taps: $taps, " + bad.joinToString())
        assertTrue("only $taps taps", taps > 30)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** 839 (owner: "some options are hard to locate"): every control with a title on a page can be found by that title in the Settings search. */
    @Test @Config(qualifiers = "w960dp-h3600dp-port-mdpi") fun everySettingIsInTheSearch() {
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        SettingsIndex.all.mapNotNull { it.foldKey }.distinct().forEach { openFold(it) }
        show()
        val seen = SettingsJump::class.java.getDeclaredField("shown").apply { isAccessible = true }.get(SettingsJump) as Map<*, *>
        val missing = ArrayList<String>(); val lost = ArrayList<String>()
        for ((s, sub) in SettingsIndex.all.map { it.section to it.subpage }.distinct()) {
            open(s, sub)
            val known = SettingsIndex.all.filter { it.section == s }.map { it.label.lowercase() }
            // (841, D704 - "ROM folders" opened Library and lit nothing: what a jump to each entry would light on its page.)
            for (e in SettingsIndex.all) if (e.section == s && e.subpage == sub && e.label.lowercase() !in seen.keys && SettingsJump.bestFor(e.label) == null) lost += "$s | $sub | ${e.foldTitle} | ${e.label}"
            // (Titles that carry the layout's, theme's or category's name change with it; "Save changes for" stands on every Home page.)
            val moving = Regex("voltcap|save changes for|this category:|^added \\(")
            // (914: Achievements' own page is walked too since the museum's entries: its "Elsewhere" rows lead to settings the search has where they live.)
            val elsewhere = if (s == "Achievements" && sub == null) setOf("elsewhere", "achievements over a game", "flash the lights on an unlock") else emptySet()
            for (l in elsewhere - "elsewhere") assertTrue(l, SettingsIndex.all.any { it.label.lowercase() == l })
            fun strangers() = seen.keys.map { it as String }.sorted().filter { t -> !moving.containsMatchIn(t) && t !in elsewhere && known.none { t in it } }
            // (868: the page before may still be leaving - a row of it that came in late stood in the list on a slow computer. What stays is missing.)
            var wait = 0; while (strangers().isNotEmpty() && wait++ < 20) { Thread.sleep(15); frames(10) }
            for (t in strangers()) missing += "$s | $sub | $t"
        }
        java.io.File("build/search839.txt").writeText(missing.joinToString("\n"))
        java.io.File("build/jump841.txt").writeText(lost.joinToString("\n"))
        for (want in listOf("ROM folders", "Steam games", "RetroAchievements", "Rediscover", "Over other apps", "Performance overlay", "Connected now", "Check for updates", "Allow everything", "Check new games"))
            assertTrue("the search doesn't reach '$want'", lost.none { it.endsWith("| $want") })
        // (every group was opened for this: closed again, the other tests here walk the page as it comes)
        (Class.forName("com.shelf.launcher.ui.FoldGroupKt").getDeclaredField("foldOpen").apply { isAccessible = true }.get(null) as MutableMap<*, *>).clear()
        assertTrue(missing.joinToString("\n"), missing.isEmpty())
    }

    /** 951: on every page of Settings, as it comes (the short view), the D-pad alone lights every key that can be touched. */
    @Test @Config(qualifiers = "w853dp-h480dp-land-mdpi") fun theDpadReachesEverySetting() {
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        show(); Features.settingsAll.value = false
        val want = System.getenv("VOLTCAP_SETTINGS")?.split(",")
        val pages = SETTINGS_CATEGORY_NAMES.filter { want == null || it in want }.flatMap { s -> listOf<Pair<String, String?>>(s to null) + SettingsIndex.all.filter { it.section == s && it.subpage != null }.map { s to it.subpage }.distinct() }
        val missed = ArrayList<String>()
        for ((section, sub) in pages) {
            open(section, sub); controllerFocus()
            fun all(m: androidx.compose.ui.test.SemanticsMatcher) = compose.onAllNodes(m, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
            fun lit() = all(isFocused()).lastOrNull()
            val keys = all(androidx.compose.ui.test.hasClickAction()).filter { SemanticsProperties.Disabled !in it.config }
            val ids = HashSet<Int>(); val words = HashSet<String>(); val open = ArrayDeque<Int>()
            fun saw() = lit()?.let { words += label(it); if (it.id !in ids) open += it.id }
            key(KeyEvent.KEYCODE_DPAD_DOWN); saw(); key(KeyEvent.KEYCODE_DPAD_RIGHT); saw()
            while (open.isNotEmpty() && ids.size < 120) {
                val at = open.removeFirst(); if (!ids.add(at)) continue
                for (k in intArrayOf(20, 22, 21, 19)) {
                    val n = all(androidx.compose.ui.test.SemanticsMatcher("id") { it.id == at }).firstOrNull() ?: break
                    if (lit()?.id != at) { compose.runOnUiThread { n.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.RequestFocus)?.action?.invoke() }; frames(1) }
                    val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()
                    compose.runOnUiThread { d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, k)); d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, k)) }; frames(2); saw()
                }
            }
            // (a card's own key does what the lit card does; the round "?" stands once more as "How to make one")
            val bad = keys.filter { it.id !in ids && label(it) !in words && label(it) !in listOf("Set up", "Connected", "?") }
            if (bad.isNotEmpty()) missed += "$section/$sub: ${bad.joinToString { "'${label(it).take(50)}'" }}"
        }
        assertTrue(missed.joinToString("\n"), missed.isEmpty())
    }

    @Test fun pages() {
        // (The simulator has no storage; Backup asks for it.)
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        val want = System.getenv("VOLTCAP_SETTINGS"); assumeTrue(want != null)
        val sections = if (want == "ALL") SETTINGS_CATEGORY_NAMES else want.split(",")
        val (w, h) = (System.getenv("VOLTCAP_SETTINGS_SIZE") ?: "960x2600").split("x").map { it.toInt() }
        val font = System.getenv("VOLTCAP_SETTINGS_FONT")?.toFloat() ?: 1f
        org.robolectric.RuntimeEnvironment.setQualifiers("w${w}dp-h${h}dp-${if (w > h) "land" else "port"}-mdpi")
        org.robolectric.RuntimeEnvironment.setFontScale(font)
        val dir = java.io.File("build/settings827/${w}x${h}_x$font" + (System.getenv("VOLTCAP_DIALOGS_THEME")?.let { "_$it" } ?: "") + (System.getenv("VOLTCAP_SETTINGS_LAYOUT")?.let { "_$it" } ?: "")).apply { mkdirs() }
        val pages = sections.flatMap { s -> listOf<Pair<String, String?>>(s to null) + SettingsIndex.all.filter { it.section == s && it.subpage != null }.map { s to it.subpage }.distinct() }
        if (System.getenv("VOLTCAP_SETTINGS_OPEN") != null) SettingsIndex.all.mapNotNull { it.foldKey }.distinct().forEach { openFold(it) }
        System.getenv("VOLTCAP_SETTINGS_LAYOUT")?.let { MotionPrefs.layout = com.shelf.launcher.data.HomeLayout.valueOf(it) } // (845: in the look of a home layout)
        show()
        frames(5)
        for ((k, p) in pages.withIndex()) {
            prepareSettingsJump(p.first, p.second, null)
            compose.runOnUiThread { page = p }
            frames(45)
            val v = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
            val name = "%03d_%s".format(k, (p.first + (p.second?.let { "__$it" } ?: "")).replace(Regex("[^A-Za-z0-9_]+"), "-"))
            java.io.File(dir, "$name.png").outputStream().use { hardwareShot(v).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            println("SETTINGSHOT $name")
        }
    }
}
