package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.RaComment
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * 899 (owner: "achievement navigation still needs a lot of improvement ... much nicer to look at and control"): the achievement page is one
 * board. The list at the left, the achievement you are on in full at the right; L1 / R1 turn the filters from anywhere, X the order, Y the
 * look, L2 / R2 a screenful; A or RIGHT goes on to its actions, B or LEFT back to it. CLOUD, not hardware evidence.
 * Pictures with VOLTCAP_SHOT899=1 -> app/build/ach899.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w790dp-h444dp-land-xhdpi")
class AchBoard899RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val app get() = RuntimeEnvironment.getApplication()
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    @org.junit.After fun putBack() { coil.Coil.reset(); Features.achView.value = Features.AchView.POWER }
    private fun badges() = coil.Coil.setImageLoader(coil.ImageLoader.Builder(app).components {
        add(coil.intercept.Interceptor { chain ->
            val k = chain.request.data.toString()
            val c = android.graphics.Color.HSVToColor(floatArrayOf((k.hashCode() and 0xffff) % 360f, 0.55f, 0.8f))
            val b = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888).apply { eraseColor(c) }
            coil.request.SuccessResult(android.graphics.drawable.BitmapDrawable(app.resources, b), chain.request, coil.decode.DataSource.MEMORY)
        })
    }.build())
    private fun words(n: SemanticsNode) = (n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty() + " " +
        n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty()).trim()
    private fun texts() = compose.onAllNodes(SemanticsMatcher("text") { words(it).isNotEmpty() }, useUnmergedTree = true).fetchSemanticsNodes().map { words(it) }
    private fun focused() = compose.onAllNodes(SemanticsMatcher("focused") { it.config.getOrNull(SemanticsProperties.Focused) == true }).fetchSemanticsNodes(atLeastOneRootRequired = false).lastOrNull()
    /** The achievement ("Trial 017") the light is on, else what it says. */
    private fun lit() = focused()?.let { f -> Regex("Trial (\\d{3})").find(words(f))?.groupValues?.get(1)?.toInt()?.toString() ?: words(f) } ?: "nothing"
    private fun dialog() = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!
    private fun key(code: Int, settle: Int = 40) {
        dialog().dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); frames(1)
        dialog().dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)); frames(settle)
    }
    private fun controllerFocus() {
        compose.runOnUiThread {
            fun first(v: android.view.View): android.view.View? = when (v) {
                is androidx.compose.ui.platform.ViewRootForTest -> v
                is android.view.ViewGroup -> (0 until v.childCount).firstNotNullOfOrNull { first(v.getChildAt(it)) }
                else -> null
            }
            val cv = first(dialog().window!!.decorView)!!
            cv.isFocusable = true; cv.requestFocusFromTouch(); cv.dispatchWindowFocusChanged(true)
        }
        frames(4)
    }
    private fun shot(name: String) {
        if (System.getenv("VOLTCAP_SHOT899") == null) return
        val v = dialog().window!!.decorView
        val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { v.draw(android.graphics.Canvas(b).apply { drawColor(android.graphics.Color.rgb(20, 22, 28)) }) }
        File("build/ach899").apply { mkdirs() }.resolve("$name.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private val game = Game("Shadow of the Colossus", "PS2", 1, SourceType.ROM, romPath = "/r/s.iso", raGameId = 899_001)
    /** 1..40: every third unlocked, 7 and 12 missable. */
    private fun list(n: Int = 40) = (1..n).map { i -> RaAchievementDetail(i, "Trial %03d ".format(i) + listOf("First Light", "A Very Long Achievement Name That Needs Two Lines", "The Last Colossus")[i % 3],
        listOf("Defeat the first colossus.", "Defeat the colossus of the northern shore without letting go of its back, being hit or using the bow, in a single attempt on Hard.", "Find every lizard.")[i * 7 % 3],
        listOf(5, 10, 25)[i % 3], "b$i", if (i == 7 || i == 12) "missable" else if (i % 5 == 0) "progression" else null,
        if (i % 3 == 0) "2026-11-0${1 + i % 9} 10:00:00" else null, null, unlockPercent = 92f - i * 2.2f, displayOrder = i) }
    private fun tag() = (System.getenv("VOLTCAP_THEME899") ?: "std") + "_" + (System.getenv("VOLTCAP_SCALE899") ?: "1") + System.getenv("VOLTCAP_SIZE899")?.let { "_" + it.substringBefore("dp") }.orEmpty()
    private var asked = 0
    private var comments by mutableStateOf<Map<Int, List<RaComment>>>(emptyMap())
    private fun open(theme: String? = null, scale: Float = 1f, l: List<RaAchievementDetail> = list()) {
        System.getenv("VOLTCAP_SIZE899")?.let { RuntimeEnvironment.setQualifiers(it) }; System.getenv("VOLTCAP_SCALE899")?.let { RuntimeEnvironment.setFontScale(it.toFloat()) } // w640dp-h480dp-land-xhdpi
        badges(); lastAchievementFilter = null; Features.achView.value = Features.AchView.POWER
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val d = androidx.compose.ui.platform.LocalDensity.current
            val content = @androidx.compose.runtime.Composable {
                androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(d.density, scale)) {
                    AchievementListDialog(game = game, achievements = l, isLoading = false, onDismiss = {}, comments = comments, onLoadComments = { asked = it }, onOpenHub = {},
                        richPresence = "Riding Agro across the Forbidden Lands, 5 colossi left") }
            }
            if (theme != null) com.shelf.launcher.ui.theme.ShelfLauncherTheme(com.shelf.launcher.ui.theme.AppTheme.valueOf(theme)) { content() } else com.shelf.launcher.ui.theme.ShelfLauncherTheme { content() }
        }
        frames(120); controllerFocus(); frames(20)
        var tries = 0
        while (lit().toIntOrNull() == null && tries++ < 4) key(KeyEvent.KEYCODE_DPAD_DOWN)
    }

    @Test fun shouldersTurnTheFiltersFromAnywhere() {
        open()
        assertEquals("1", lit())
        repeat(3) { key(KeyEvent.KEYCODE_DPAD_DOWN) }
        assertEquals("4", lit())
        key(KeyEvent.KEYCODE_BUTTON_R1) // Locked: 1 2 4 5 ...
        assertEquals("the light is on the first locked one", "1", lit())
        key(KeyEvent.KEYCODE_DPAD_DOWN); key(KeyEvent.KEYCODE_DPAD_DOWN)
        assertEquals("4", lit())
        key(KeyEvent.KEYCODE_BUTTON_R1) // Unlocked: 3 6 9 ...
        assertEquals("3", lit())
        assertTrue("nothing locked is listed", texts().none { it.startsWith("Trial 001") })
        key(KeyEvent.KEYCODE_BUTTON_L1)
        assertEquals("back in Locked where you were", "4", lit())
        key(KeyEvent.KEYCODE_BUTTON_L1)
        assertEquals("and in All", "4", lit())
        key(KeyEvent.KEYCODE_BUTTON_L1)
        assertEquals("the first filter stays", "4", lit())
    }

    @Test fun theOneYouAreOnStandsInFullBesideTheList() {
        open()
        val d = list()
        for (i in 1..5) {
            val a = d[i - 1]
            assertTrue("$i: its description is shown", texts().any { it == a.description })
            key(KeyEvent.KEYCODE_DPAD_DOWN)
        }
        assertEquals("6", lit())
    }

    @Test fun rightAndAGoToItsActionsLeftAndBBack() {
        open()
        key(KeyEvent.KEYCODE_DPAD_DOWN)
        key(KeyEvent.KEYCODE_DPAD_RIGHT)
        assertEquals("Comments", lit())
        key(KeyEvent.KEYCODE_DPAD_RIGHT)
        assertTrue(lit(), lit().startsWith("Pin"))
        key(KeyEvent.KEYCODE_DPAD_LEFT); key(KeyEvent.KEYCODE_DPAD_LEFT)
        assertEquals("2", lit())
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        assertEquals("Comments", lit())
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        assertEquals("the comments are asked for only now", 2, asked)
        compose.runOnUiThread { comments = mapOf(2 to (1..12).map { RaComment("Player $it", "2026-10-0${1 + it % 9} 10:00:00", "Hint number $it: stand on the ledge.") }) }
        frames(40)
        assertTrue("the light is on a comment: ${lit()}", lit().contains("Hint number"))
        shot("${tag()}_comments")
        val was = lit(); key(KeyEvent.KEYCODE_DPAD_DOWN); assertTrue(lit() != was && lit().contains("Hint number"))
        key(KeyEvent.KEYCODE_BACK)
        assertEquals("B closes the comments", "Comments 12", lit())
        key(KeyEvent.KEYCODE_BACK)
        assertEquals("B goes back to the achievement", "2", lit())
    }

    @Test fun jumpOrderAndLook() {
        open()
        key(KeyEvent.KEYCODE_BUTTON_R2); assertEquals("7", lit())
        key(KeyEvent.KEYCODE_BUTTON_R2); key(KeyEvent.KEYCODE_BUTTON_R2); assertEquals("19", lit())
        key(KeyEvent.KEYCODE_BUTTON_L2); assertEquals("13", lit())
        val order = texts().first { it.startsWith("Order: ") }
        key(KeyEvent.KEYCODE_BUTTON_X)
        assertFalse(texts().contains(order)); assertEquals("the same achievement in the new order", "13", lit())
        for (v in listOf(Features.AchView.TROPHY, Features.AchView.BADGES, Features.AchView.LIST, Features.AchView.POWER)) {
            key(KeyEvent.KEYCODE_BUTTON_Y)
            assertEquals(v, Features.achView.value); assertEquals("$v", "13", lit())
        }
    }

    @Test fun upReachesTheFiltersAndDownComesBack() {
        open()
        key(KeyEvent.KEYCODE_DPAD_UP)
        assertTrue("on the filters: ${lit()}", lit() == "Show: All")
        key(KeyEvent.KEYCODE_DPAD_RIGHT)
        assertTrue("Locked is on, the light still on the filters", lit() == "Show: Locked" && texts().none { it.startsWith("Trial 003") })
        key(KeyEvent.KEYCODE_DPAD_DOWN); assertEquals("1", lit())
    }

    /** Four achievements at the least on a Thor (one before), and the page keeps its size whatever the filter. */
    @Test fun roomForTheList() {
        open()
        val whole = compose.onAllNodes(SemanticsMatcher("row") { Regex("Trial \\d{3}").containsMatchIn(words(it)) && it.config.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick) }).fetchSemanticsNodes()
            .count { it.boundsInRoot.height >= it.size.height - 1f && it.size.height > 0 }
        assertTrue("$whole whole achievements", whole >= if (System.getenv("VOLTCAP_SCALE899") == null && System.getenv("VOLTCAP_SIZE899") == null) 4 else 1)
    }

    // ---- every game (Achievements screen)

    private var gone = 0; private var opened: Game? = null
    private fun hub(n: Int = 30) {
        System.getenv("VOLTCAP_SIZE899")?.let { RuntimeEnvironment.setQualifiers(it) }; System.getenv("VOLTCAP_SCALE899")?.let { RuntimeEnvironment.setFontScale(it.toFloat()) }
        badges(); Features.achHubView.value = Features.AchHubView.POWER
        val games = (1..n).map { Game("Trial %03d".format(it) + listOf(" Quest", " of the Colossus and the Very Long Subtitle", " Kart")[it % 3], "SNES", 1, SourceType.ROM, romPath = "/r/$it.sfc", raGameId = 1000 + it) }
        val done = games.mapIndexed { i, g -> com.shelf.launcher.data.RaCompletionEntry(GameID = g.raGameId, Title = g.name, ConsoleName = "SNES", ImageIcon = "/Images/$i.png", MaxPossible = 40, NumAwarded = (i * 7) % 41, NumAwardedHardcore = 0,
            MostRecentAwardedDate = "2026-11-%02d 10:00:00".format(30 - i % 30)) }.associateBy { it.GameID!! }
        val recent = (1..20).map { com.shelf.launcher.data.RaRecentAchievement(Date = "2026-12-%02d 10:00:00".format(29 - it), AchievementID = it, Title = "Trial %03d done".format(it), Points = 5, BadgeName = "$it", GameTitle = "Trial %03d".format(it), ConsoleName = "SNES", GameID = 1000 + it) }
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme(com.shelf.launcher.ui.theme.AppTheme.valueOf(System.getenv("VOLTCAP_THEME899") ?: "EMBER")) {
            androidx.compose.runtime.key(gone) { AchievementsHub(games, done, recent, true, { opened = it }, {}, {}) } } }
        frames(120); controllerFocus(); frames(20)
        var tries = 0
        while (lit().toIntOrNull() == null && tries++ < 4) key(KeyEvent.KEYCODE_DPAD_DOWN)
    }

    @Test fun theHubTurnsAndJumpsTheSameWay() {
        HubPlace.game = null; HubPlace.tab = null
        hub()
        assertEquals("1", lit()); shot("${tag()}_hub_POWER")
        key(KeyEvent.KEYCODE_DPAD_RIGHT); assertEquals("2", lit())
        key(KeyEvent.KEYCODE_BUTTON_R2); assertEquals("8", lit())
        for (v in listOf(Features.AchHubView.SCORECARD, Features.AchHubView.LIST, Features.AchHubView.POWER)) {
            key(KeyEvent.KEYCODE_BUTTON_Y); assertEquals(v, Features.achHubView.value); assertEquals("$v", "8", lit()); shot("${tag()}_hub_$v")
        }
        key(KeyEvent.KEYCODE_DPAD_CENTER); assertEquals("Trial 008", opened!!.name.take(9))
        assertEquals("it comes back to that game", 1008, HubPlace.game)
        key(KeyEvent.KEYCODE_BUTTON_R1); assertTrue("near completion: ${lit()}", lit().toIntOrNull() != null); shot("${tag()}_hub_near")
        key(KeyEvent.KEYCODE_BUTTON_R1); assertEquals("timeline", "1", lit()); shot("${tag()}_hub_timeline")
        key(KeyEvent.KEYCODE_DPAD_DOWN); assertEquals("2", lit())
    }

    @Test fun backFromAGameTheHubStandsWhereYouLeftIt() {
        HubPlace.game = 1020; HubPlace.tab = "GAMES"
        hub()
        assertEquals("20", lit())
        val f = focused()!!; assertTrue("whole in view: ${f.boundsInRoot}", f.boundsInRoot.height >= f.size.height - 1f)
        HubPlace.game = null; HubPlace.tab = null
    }

    /** B in a game's achievements goes back to the screen it was opened from. */
    @Test fun bGoesBackToTheHub() {
        val s = listOf("src/main/java/com/shelf/launcher/ui/LauncherScreen.kt", "app/src/main/java/com/shelf/launcher/ui/LauncherScreen.kt").map(::File).first { it.exists() }.readText()
        assertTrue(s.contains("onOpenGame = { g -> hubScreen = null; HubPlace.from = true;"))
        assertEquals("from the list and from the Cross menu's column", 2, Regex.fromLiteral("if (HubPlace.from) { HubPlace.from = false; hubScreen = HubScreen.ACHIEVEMENTS }").findAll(s).count())
        assertTrue("other ways in don't come back to it", s.contains("viewingAchievementsForGame = null; HubPlace.from = false"))
    }

    @Test fun pictures() {
        org.junit.Assume.assumeTrue(System.getenv("VOLTCAP_SHOT899") != null)
        open(System.getenv("VOLTCAP_THEME899"), System.getenv("VOLTCAP_SCALE899")?.toFloat() ?: 1f)
        val t = tag()
        repeat(4) { key(KeyEvent.KEYCODE_DPAD_DOWN) }
        for (v in Features.AchView.values()) { shot("${t}_$v"); key(KeyEvent.KEYCODE_BUTTON_Y) }
        repeat(3) { key(KeyEvent.KEYCODE_BUTTON_R1) }; shot("${t}_next")
        key(KeyEvent.KEYCODE_BUTTON_L1); key(KeyEvent.KEYCODE_DPAD_RIGHT); shot("${t}_pane")
    }
}
