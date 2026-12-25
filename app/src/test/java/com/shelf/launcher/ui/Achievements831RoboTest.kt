package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AchievementSeen
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaAchievementDetail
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
import java.time.Duration

/**
 * 831: a Steam game's achievements on the shared page in its four views and inside the layouts' own windows, and the new unlocks that
 * now play there: once, skipped by any button without closing the page. VOLTCAP_ACH831=1 writes pictures to app/build/ach831 (CLOUD RENDER).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-xhdpi")
class Achievements831RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val app get() = RuntimeEnvironment.getApplication()

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun words(n: SemanticsNode) = (n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty() + " " +
        n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty()).trim()
    private fun texts() = compose.onAllNodes(SemanticsMatcher("text") { words(it).isNotEmpty() }, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).map { words(it) }
    private fun shot(name: String) {
        if (System.getenv("VOLTCAP_ACH831") == null) return
        val v = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!.window!!.decorView
        val f = java.io.File("build/ach831").apply { mkdirs() }.resolve("$name.png")
        java.io.FileOutputStream(f).use { hardwareShot(v).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
    @org.junit.After fun putBack() { coil.Coil.reset() } // (the loader is shared by the whole test run)
    /** Badge pictures without a network: each address its own plain picture. */
    private fun badges() = coil.Coil.setImageLoader(coil.ImageLoader.Builder(app).components {
        add(coil.intercept.Interceptor { chain ->
            val k = chain.request.data.toString()
            val c = android.graphics.Color.HSVToColor(floatArrayOf((k.hashCode() and 0xffff) % 360f, 0.55f, if (k.endsWith("_g")) 0.35f else 0.8f))
            val b = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888).apply { eraseColor(c) }
            coil.request.SuccessResult(android.graphics.drawable.BitmapDrawable(app.resources, b), chain.request, coil.decode.DataSource.MEMORY)
        })
    }.build())

    private val game = Game("Forts", "Steam", 1, SourceType.ROM, steamAppId = 410900)
    private fun list(n: Int = 14) = (1..n).map { i ->
        RaAchievementDetail(-1000 - i, listOf("First Light", "Hold the Line", "A Very Long Achievement Name That Needs Two Lines", "Demolition Crew")[i % 4] + " $i",
            "Win a skirmish without losing a single reactor $i.", null, "https://cdn.example/ach$i.jpg", null,
            if (i % 3 == 0) null else if (i == 1) "" else "2026-11-0${1 + i % 9} 10:00:00", null, unlockPercent = 3f + i * 5, displayOrder = i)
    }

    @Test fun steamOnTheSharedPageInEveryView() {
        badges()
        var view by mutableStateOf(Features.AchView.POWER)
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            androidx.compose.runtime.key(view) {
                AchievementListDialog(game = game, achievements = list(), isLoading = false, onDismiss = {}, title = "Steam achievements") }
        } }
        for (v in Features.AchView.values()) {
            Features.achView.value = v
            compose.runOnUiThread { view = v }
            frames(60)
            val t = texts()
            assertTrue("$v: the page is up: $t", t.any { "Steam achievements" in it })
            assertFalse("$v: points Steam doesn't have: $t", t.any { Regex("""\b0 ?(pts|/ 0|points)\b""").containsMatchIn(it) || it == "Points" })
            assertFalse("$v: missable filters: $t", t.any { it.startsWith("Missable") })
            shot("steam_$v")
        }
        Features.achView.value = Features.AchView.POWER
    }

    /** Opens the window's own Achievements page, as AchFirstRowRoboTest does. */
    private fun openPage() {
        val ach = SemanticsMatcher("achievements control") { n -> n.config.contains(SemanticsActions.OnClick) &&
            words(n).lowercase().split(Regex("[^a-z]+")).filter { it.isNotEmpty() }.let { w -> w.isNotEmpty() && w.all { it in setOf("achievements", "trophies") } } }
        val found = compose.onAllNodes(ach).fetchSemanticsNodes()
        if (found.isNotEmpty()) compose.onAllNodes(ach)[found.size - 1].performSemanticsAction(SemanticsActions.OnClick)
        else repeat(2) { key(KeyEvent.KEYCODE_BUTTON_R1); frames(30) }
        frames(30)
    }
    private fun key(code: Int, up: Boolean = true) {
        val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!
        d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); frames(1)
        if (up) { d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)); frames(1) }
    }
    private fun moment() = texts().any { it == "NEW UNLOCKS" || it == "NEW UNLOCK" }

    private fun window(layout: HomeLayout): () -> Boolean {
        badges()
        var closed = false
        val key = AchievementSeen.keyFor(game)!!
        val l = list()
        AchievementSeen.observe(app, key, emptySet(), l.size)
        AchievementSeen.observe(app, key, setOf(l[0].id, l[1].id), l.size)
        assertEquals(setOf(l[0].id, l[1].id), AchievementSeen.pending(app, key))
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            GameWindow(layout, game, LauncherUiState().copy(raAchievementDetails = mapOf(game.stableKey to l)), emptyMap(), onClose = { closed = true }, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } }
        frames(120)
        assertFalse("$layout: nothing plays before the page is open", moment())
        openPage()
        return { closed }
    }

    @Test fun newUnlocksPlayOnceInTheWindow() {
        val closed = window(HomeLayout.SHELF)
        frames(30)
        assertTrue("plays on the page: ${texts()}", moment())
        shot("moment_SHELF")
        frames(420)
        assertFalse("goes by itself", moment())
        assertTrue(AchievementSeen.pending(app, AchievementSeen.keyFor(game)!!).isEmpty())
        shot("page_SHELF")
        assertFalse(closed())
    }

    @Test fun aButtonSkipsItAndKeepsThePage() {
        val closed = window(HomeLayout.CLASSIC)
        assertTrue("plays: ${texts()}", moment())
        key(KeyEvent.KEYCODE_BUTTON_B)
        frames(30)
        assertFalse("skipped", moment()); assertFalse("the window stays", closed())
        assertTrue("still on the achievements: ${texts()}", texts().any { "Hold the Line" in it })
        assertTrue(AchievementSeen.pending(app, AchievementSeen.keyFor(game)!!).isEmpty())
        shot("page_CLASSIC")
    }

    /** Every window's own page with a Steam list: no made-up points, no stand-in where Steam gave no date. */
    @Test fun steamInEveryWindow() {
        badges()
        val key = AchievementSeen.keyFor(game)!!
        val l = list()
        AchievementSeen.observe(app, key, emptySet(), l.size)
        var layout by mutableStateOf(HomeLayout.CLASSIC)
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.runtime.key(layout) {
            GameWindow(layout, game, LauncherUiState().copy(raAchievementDetails = mapOf(game.stableKey to l)), emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } } }
        val bad = mutableListOf<String>()
        for (h in HomeLayout.values()) {
            if (h !in HomeLayout.pickable) continue
            compose.runOnUiThread { layout = h }
            frames(90); openPage()
            val t = texts()
            shot("win_$h")
            t.filter { Regex("""(^|\s)0\s?(pts|PTS|PT|G|points|P)\b|^[-—]$|— PT|no date|\+0\b""").containsMatchIn(it) }.distinct().forEach { bad += "$h: \"$it\"" }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun everyRevealAsAPicture() {
        badges()
        var look by mutableStateOf(Features.UnlockLook.VOLT)
        compose.mainClock.autoAdvance = false
        val moments = listOf(0f, 0.15f, 0.30f, 0.45f, 0.55f, 0.62f, 0.72f, 0.85f, 1f)
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.ui.window.Dialog({}, androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
            androidx.compose.foundation.layout.Column(androidx.compose.ui.Modifier.padding(top = androidx.compose.ui.unit.Dp(48f))) {
                for (l in Features.UnlockLook.values()) androidx.compose.foundation.layout.Row {
                    for (m in moments) androidx.compose.foundation.layout.Box { StageSlot(StageBadge(1, "https://cdn.example/a", l.label, null), m, false, androidx.compose.ui.unit.Dp(52f), achievementStyle(), unlockPose(l)) }
                }
            }
        } } }
        frames(30)
        shot("reveals")
        look = Features.UnlockLook.FLIP
        assertTrue(texts().any { it == look.label })
    }
}
