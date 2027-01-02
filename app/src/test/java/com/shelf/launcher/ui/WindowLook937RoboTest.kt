package com.shelf.launcher.ui

import androidx.compose.ui.semantics.getOrNull
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * 937: pictures only - any layout's game window with a cover, its facts and its pages, and one of a game nothing is known about.
 * VOLTCAP_WINLOOK=SPOT,CIRCUIT (or ALL) -> app/build/winlook937 (CLOUD RENDER; covers out of app/build/realart where they are there).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h540dp-land-mdpi")
class WindowLook937RoboTest(private val layout: HomeLayout?, private val bare: Boolean) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun cases(): List<Array<Any?>> {
            val want = System.getenv("VOLTCAP_WINLOOK")?.takeIf { it.isNotBlank() } ?: return listOf(arrayOf(null, false))
            return HomeLayout.entries.filter { want == "ALL" || it.name in want.split(",") }.flatMap { l -> listOf(arrayOf<Any?>(l, false), arrayOf<Any?>(l, true)) }
        }
    }
    private val compose = createComposeRule()
    /** 949: VOLTCAP_WINSIZE=640x480 (dp): another screen. */
    private val size = org.junit.rules.TestRule { base, _ -> object : org.junit.runners.model.Statement() { override fun evaluate() {
        System.getenv("VOLTCAP_WINSIZE")?.split("x")?.let { (w, h) -> org.robolectric.RuntimeEnvironment.setQualifiers("w${w}dp-h${h}dp-land-mdpi") }
        base.evaluate()
    } } }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(size).around(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun settle() { frames(40); repeat(if (bare) 8 else 25) { Thread.sleep(40); frames(4) }; frames(60) }

    @Test fun window() {
        val l = layout ?: return
        Features.warmUiStores()
        // (940: VOLTCAP_STARTER=Lantern_Night: one of the invented games with its drawn cover, build/starterart)
        val own = System.getenv("VOLTCAP_STARTER")?.takeIf { it.isNotBlank() }
        val name = System.getenv("VOLTCAP_WINNAME")?.takeIf { it.isNotBlank() } /* (942: another name, a very long one) */ ?: (if (bare) "A Quiet Little Game" else own?.replace('_', ' ') ?: "Chrono Trigger")
        val g = Game(name, if (bare) "N64" else if (own != null) System.getenv("VOLTCAP_STARTERON") ?: "PS1" else "SNES", 1, SourceType.ROM, romPath = "/r/x.rom")
        val box = File(if (own != null) "build/starterart/box_$own.png" else "build/realart/box_Chrono_Trigger.png"); val sna = File(if (own != null) "build/starterart/sna_$own.png" else "build/realart/sna_Chrono_Trigger.png")
        val art = if (box.exists() && !bare) mapOf(g.stableKey to GameArt(gridUrl = box.absolutePath, heroUrl = sna.absolutePath)) else emptyMap()
        // (the home has just shown the cover: its shape is known)
        if (box.exists()) android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }.also { android.graphics.BitmapFactory.decodeFile(box.absolutePath, it) }.let { CoverAspects.note(box.absolutePath, it.outWidth.toFloat(), it.outHeight.toFloat()) }
        val ach = (1..12).map { i -> com.shelf.launcher.data.RaAchievementDetail(i, "Achievement $i", "What you do to earn number $i", 5 + i, if (own != null) File("build/starterart/badge${i % 12}.png").absolutePath else null, null, if (i % 3 == 0) "2026-11-01 10:00:00" else null, null, unlockPercent = 10f + i, displayOrder = i) }
        val meta = GameMetadata(name, "Three friends find a gate that leads through time. What they see at the other end of it sends them from the first people to the last day, to keep the world from ending.", 1995, 91, 34,
            listOf("Role-playing"), "Studio North", 14.0, 24.5, 41.0)
        val st = LauncherUiState(games = listOf(g), appearance = AppearanceSettings(homeLayout = l), art = art)
            .let { if (bare) it else it.copy(metadata = mapOf(g.stableKey to meta), raAchievementDetails = mapOf(g.stableKey to ach), playtime = mapOf(g.stableKey to 80_000_000L), lastPlayedAt = mapOf(g.stableKey to System.currentTimeMillis() - 86_400_000L)) }
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { GameWindow(l, g, st, art, onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}, options = listOf(WinOption("Add to favorites") {}, WinOption("Game settings") {}, WinOption("Hide from library") {})) } }
        if (System.getenv("VOLTCAP_WINREACH") != null) { reach(l); return }
        settle()
        val dlg = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!
        fun shot(what: String) = java.io.FileOutputStream(File(File("build/winlook937").apply { mkdirs() }, "${l}_$what.png")).use { o -> hardwareShot(dlg.window!!.decorView).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, o) }
        shot(if (bare) "bare" else "game")
        if (!bare) { settle(); shot("later") }
        for (pg in 1..3) {
            for (act in listOf(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.ACTION_UP)) { dlg.dispatchKeyEvent(android.view.KeyEvent(act, android.view.KeyEvent.KEYCODE_BUTTON_R1)); frames(1) }
            frames(60); shot("${if (bare) "bare" else "game"}$pg")
        }
    }

    /** 951 (VOLTCAP_WINREACH=1): on every page of the window the D-pad alone lights every key that can be touched. */
    private fun reach(l: HomeLayout) {
        frames(60)
        val dlg = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!
        fun nodes(m: androidx.compose.ui.test.SemanticsMatcher) = compose.onAllNodes(m, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
            .filter { n -> (n.root as? androidx.compose.ui.platform.ViewRootForTest)?.view?.rootView === dlg.window!!.decorView.rootView }
        fun lit() = nodes(androidx.compose.ui.test.isFocused()).lastOrNull()
        fun word(n: androidx.compose.ui.semantics.SemanticsNode): String = ((n.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }.map { it.text } +
            n.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription) { emptyList() }).joinToString(" ") + " " + n.children.joinToString(" ") { word(it) }).trim().take(40)
        fun press(k: Int) { compose.runOnUiThread { for (a in 0..1) dlg.dispatchKeyEvent(android.view.KeyEvent(0, 0, a, k, 0)) }; frames(3) }
        for (pg in 0..3) {
            if (pg > 0) { press(android.view.KeyEvent.KEYCODE_BUTTON_R1); frames(40) }
            val keys = nodes(androidx.compose.ui.test.hasClickAction()).filter { n -> androidx.compose.ui.semantics.SemanticsProperties.Disabled !in n.config && n.boundsInWindow.let { it.width > 2f && it.height > 2f } }
            val first = lit() ?: run { press(20); lit() }
            val seen = LinkedHashSet<Int>(); val words = HashSet<String>(); val open = ArrayDeque<Int>(); first?.let { open += it.id; words += word(it) }
            while (open.isNotEmpty() && seen.size < 60) {
                val at = open.removeFirst(); if (!seen.add(at)) continue
                for (k in intArrayOf(20, 22, 21, 19)) {
                    val n = nodes(androidx.compose.ui.test.SemanticsMatcher("id") { it.id == at }).firstOrNull() ?: break
                    if (lit()?.id != at) { compose.runOnUiThread { n.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.RequestFocus)?.action?.invoke() }; frames(2) }
                    press(k)
                    lit()?.let { words += word(it); if (it.id !in seen) open += it.id }
                }
            }
            // (a text or a list that scrolls first: straight on, as you would)
            val path = ArrayList<String>()
            if (keys.any { it.id !in seen }) for (k in listOf(20, 22, 19, 21)) repeat(24) { press(k); frames(6); lit()?.let { n -> seen += n.id; words += word(n); if (path.lastOrNull() != "$k ${word(n)}") path += "$k ${word(n)}" } }
            val bad = keys.filter { it.id !in seen && (word(it).isEmpty() || word(it) !in words) && !word(it).startsWith("B ") && !word(it).startsWith("X ") } // (the hints of B and X are keys already)
            println("WREACH\t$l ${if (bare) "bare" else "game"} $pg\tkeys ${keys.size}\tlit ${seen.size}\t${bad.size}\t'${first?.let { word(it) }}'\t${bad.joinToString("; ") { "'${word(it)}' ${it.boundsInWindow}" }.replace("Rect.fromLTRB", "")}${if (bad.isEmpty()) "" else "\tPATH $path"}")
        }
    }

    /** 937: a tall cover takes its own width beside the words; not known yet, or a wide one: the whole place, as before. */
    @Test fun aCoversOwnRoom() {
        org.junit.Assert.assertEquals(160f, coverRoom(0.7f, 228f, 228f), 1f)
        org.junit.Assert.assertEquals(228f, coverRoom(null, 228f, 228f), 0f)
        org.junit.Assert.assertEquals(228f, coverRoom(1.4f, 228f, 228f), 0f)
        org.junit.Assert.assertEquals(91f, coverRoom(0.1f, 228f, 228f), 1f)
    }

    /** 937: Circuit board's chip beside its sheet: always inside the window, the sheet wide enough for its keys - else no chip. */
    @Test fun theChipLeavesTheSheetItsRoom() {
        for (w in listOf(400f, 525f, 680f, 746f, 916f, 1200f)) for (h in listOf(290f, 412f, 512f)) for (f in listOf(1f, 1.3f, 1.6f)) for (shape in listOf(null, 0.7f, 1f, 1.4f)) {
            val r = chipRoom(w, h, f, shape)
            org.junit.Assert.assertTrue("$w x $h x$f $shape", r.total <= w && r.chipH <= h)
            if (r.beside) org.junit.Assert.assertTrue("$w x $h x$f $shape: ${r.total - r.chipW - CHIP_GAP}", r.total - r.chipW - CHIP_GAP >= 340f * f - 0.5f)
        }
        org.junit.Assert.assertTrue(chipRoom(916f, 512f, 1f).beside)
        org.junit.Assert.assertFalse(chipRoom(400f, 700f, 1f).beside)
    }
}
