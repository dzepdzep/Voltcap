package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 809 (D447 / D448, owner 2 Dec: "preserve Night's MAKER metadata when very long game names are displayed", "preserve Storage's Save
 * Sync status message regardless of game-name length"; "investigate related layouts"). Every layout's game window on the JVM at the
 * KONKR (640 x 427 dp) and RP Classic (620 x 540 dp) with x1.3 as the handhelds set it (display x1.15, font x1.3), the long271 fixture's
 * very long Unicode name, 48 / 120 achievements and the save line ("Save sync off for this game"). The device graders'
 * two rules, applied to the main page:
 *  - readcheck "facts": a window text laid out with no room (0 width or height) or never placed by its row / column is not shown
 *    (unless it gives way by design, QaClip.GivesWay);
 *  - geomcheck "facts" (update 471): a fact's label (capitals) shown with the value right under it hidden or cut (< 60 % in view).
 * CLOUD RENDER - popclip on the handheld is the final word.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
class WinFacts809RoboTest(private val layout: HomeLayout, private val screen: String) {
    companion object {
        const val LONG = "Aaa · Ünïcödé Ädventure: Reise durch die Überflüssig Langen Titelzeilen (Special Edition) 完全版"
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun cases(): List<Array<Any?>> = HomeLayout.entries.filter { it.styleHome || it == HomeLayout.CLASSIC }
            .flatMap { l -> listOf("KONKR", "RPClassic").map { arrayOf<Any?>(l, it) } } +
            // (stress: a shorter screen than any handheld's, so the tight case the device saw happens here too)
            listOf(HomeLayout.NIGHT, HomeLayout.STORAGE).flatMap { l -> listOf("KONKRshort", "KONKRshorter").map { arrayOf<Any?>(l, it) } }
        private val LAB = Regex("[A-Z][A-Z .&/'-]{1,21}")
    }

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    // (853: a save line there is something to tell in - without save sync set up the window has none; this one is longer than that was)
    private val sync = com.shelf.launcher.data.CloudSync
    private var before: com.shelf.launcher.data.CloudSyncSettings? = null
    @org.junit.Before fun warm() { Features.warmUiStores(); val app = org.robolectric.RuntimeEnvironment.getApplication(); sync.load(app); before = sync.state.value.settings; sync.updateSettings(app) { it.copy(connected = true, syncSaves = true) } }
    @org.junit.After fun back() { before?.let { b -> sync.updateSettings(org.robolectric.RuntimeEnvironment.getApplication()) { b } } }

    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun SemanticsNode.up() = generateSequence(this) { it.parent }
    private fun SemanticsNode.text() = config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
    /** The text's own laid-out box (boundsInRoot is already clipped by scrolls and parents). */
    private fun SemanticsNode.full(): Rect = Rect(positionInRoot, androidx.compose.ui.geometry.Size(size.width.toFloat(), size.height.toFloat()))
    private fun SemanticsNode.visible(scene: Rect): Rect {
        return boundsInRoot.intersect(scene)
    }

    @Test fun factsKeepTheirRoom() {
        // (the window is a dialog over the whole screen: the screen itself is set - x1.3 as the handhelds set it, display x1.15 and
        // font x1.3: KONKR 640 x 427 dp -> 556 x 371 dp, RP Classic 620 x 540 -> 539 x 470; the stress screens shorter still)
        val (w, h) = when (screen) { "KONKR" -> 556 to 371; "KONKRshort" -> 556 to 330; "KONKRshorter" -> 556 to 300; else -> 539 to 470 }
        org.robolectric.RuntimeEnvironment.setQualifiers("w${w}dp-h${h}dp-land-mdpi")
        org.robolectric.RuntimeEnvironment.setFontScale(1.3f)
        val g = Game(LONG, "PS2", 1, SourceType.ROM, romPath = "/r/l.iso")
        val state = LauncherUiState(games = listOf(g)).copy(raProgress = mapOf(g.stableKey to RaGameProgress(NumPossibleAchievements = 120, NumAchieved = 48)))
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            GameWindow(layout, g, state, emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}, syncOn = false)
        }
        frames(180)
        val scene = Rect(0f, 0f, w.toFloat(), h.toFloat())
        val all = ArrayList<SemanticsNode>()
        fun collect(n: SemanticsNode) { all += n; if (!n.config.isClearingSemantics) n.children.forEach { collect(it) } }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { collect(it) }
        val texts = all.filter { !it.text().isNullOrBlank() }
        val problems = ArrayList<String>()
        for (t in texts) {
            if (t.up().any { it.config.getOrNull(QaClip.GivesWay) == true }) continue
            // (the window's keys - controls - are the popup gate's: a key waiting behind More / on another page has no size by design)
            if (t.up().any { it.config.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick) } &&
                t.text()!!.trim().length <= 14) continue
            val b = t.full()
            if (!t.layoutInfo.isPlaced) {
                // only a text whose parent IS placed: a whole page / window left out is not this rule
                if (t.layoutInfo.parentInfo?.isPlaced == true) problems += "'${t.text()!!.take(30)}' not placed (a full row / column dropped it)"
            } else if (b.width <= 0.5f || b.height <= 0.5f) problems += "'${t.text()!!.take(30)}' has no room (${b.width} x ${b.height})"
        }
        // a label shown with its value under it out of view
        val placed = texts.filter { it.layoutInfo.isPlaced && it.size.width > 0 && it.size.height > 0 }
        for (lab in placed) {
            val lt = lab.text()!!.trim()
            if (!LAB.matches(lt)) continue
            val lf = lab.full(); val lv = lab.visible(scene)
            if (lv.height < lf.height * 0.5f || lv.width <= 0f) continue
            if (placed.any { v -> v !== lab && kotlin.math.abs(v.full().top - lf.top) <= 8f && v.full().left >= lf.right - 2f }) continue
            val under = placed.filter { v -> v !== lab && kotlin.math.abs(v.full().left - lf.left) <= 6f &&
                v.full().top in (lf.bottom - 8f)..(lf.bottom + 12f) && !LAB.matches(v.text()!!.trim()) }
            val v = under.minByOrNull { it.full().top } ?: continue
            val vv = v.visible(scene)
            if (vv.height.coerceAtLeast(0f) < v.full().height * 0.6f)
                problems += "$lt shown, its value '${v.text()!!.take(24)}' ${if (vv.height <= 0f) "hidden" else "cut (${vv.height.toInt()} of ${v.full().height.toInt()})"}"
        }
        // (the owner's two: Night's MAKER with its value, Storage's save line - in view at rest, whatever the name's length)
        fun inView(t: String, next: Boolean = false): String? {
            val n = placed.firstOrNull { it.text()!!.trim().equals(t, ignoreCase = true) } ?: return "'$t' not on the page"
            val v = n.visible(scene); if (v.height < n.full().height * 0.9f || v.width < n.full().width * 0.9f) return "'$t' not in view"
            if (next) {
                val lf = n.full()
                val value = placed.filter { o -> o !== n && (kotlin.math.abs(o.full().top - lf.top) <= 8f && o.full().left >= lf.right - 2f ||
                    kotlin.math.abs(o.full().left - lf.left) <= 6f && o.full().top in (lf.bottom - 8f)..(lf.bottom + 12f)) }
                    .minByOrNull { it.full().top } ?: return "'$t' has no value beside or under it"
                val vv = value.visible(scene); if (vv.height < value.full().height * 0.9f) return "'$t' value '${value.text()}' not in view"
            }
            return null
        }
        // Night: MAKER with its value in view at rest where the panel holds it (RP Classic); on the KONKR's short panel (x1.3: ~95 x 150 dp)
        // it is the panel's scroll list (cue + D-pad stop, 682ag) - MAKER must be IN it and never split from its value at rest (rule
        // above); whether it should be in view at rest there is the owner's decision (809 report).
        if (layout == HomeLayout.NIGHT && screen == "RPClassic") inView("MAKER", next = true)?.let { problems += it }
        if (layout == HomeLayout.NIGHT) {
            val maker = placed.firstOrNull { it.text()!!.trim() == "MAKER" }
            if (maker == null) problems += "MAKER not on the Night page"
            else if (maker.visible(scene).height < maker.full().height * 0.9f &&
                maker.up().none { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)?.let { r -> r.maxValue() > 0f } == true })
                problems += "MAKER out of view and not in a scroll list"
        }
        if (layout == HomeLayout.STORAGE) inView("Save sync off for this game")?.let { problems += it }
        if (problems.isNotEmpty() || System.getenv("WINFACTS809_SHOTS") != null) runCatching {
            val dir = java.io.File("build/winfacts809").apply { mkdirs() }
            val views = listOfNotNull(host, org.robolectric.shadows.ShadowDialog.getLatestDialog()?.window?.decorView)
            views.forEachIndexed { i, v ->
                if (v.width <= 0 || v.height <= 0) return@forEachIndexed
                val bm = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
                java.io.FileOutputStream(java.io.File(dir, "${layout}_${screen}_$i.png")).use { bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            }
        }.onFailure { println("WINFACTS809 capture failed: $it") }
        assertTrue("$layout $screen x1.3 long name: ${problems.size} problem(s)\n" + problems.joinToString("\n"), problems.isEmpty())
    }
}
