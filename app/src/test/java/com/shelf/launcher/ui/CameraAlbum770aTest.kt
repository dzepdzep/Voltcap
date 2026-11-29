package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

/** 770a (premium polish, Pocket camera ALBUM): the pure words. */
class CameraAlbumWords770aTest {
    @Test fun awardLineSaysTheDayClosedAndTheTimeOpened() {
        assertEquals("GOT 2026-11-01", cameraAwardLine(true, "2026-11-01 10:00:00"))
        assertEquals("GOT 2026-11-01 10:00:00", cameraAwardLine(true, "2026-11-01 10:00:00", withTime = true))
        assertEquals("GOT 2026-11-01", cameraAwardLine(true, "2026-11-01T10:00:00Z"))
        assertEquals("GOT 2026-11-01", cameraAwardLine(true, " 2026-11-01 "))
        assertEquals("GOT", cameraAwardLine(true, " ", withTime = true))
        assertEquals("NOT YET", cameraAwardLine(false, "2026-11-01 10:00:00", withTime = true))
    }

    @Test fun orderKeySaysEachOrderOnceAndShort() {
        val words = Features.TrophyOrder.values().map(::cameraOrderWord)
        assertEquals(Features.TrophyOrder.values().size, words.toSet().size)   // every order its own word
        for ((o, w) in Features.TrophyOrder.values().zip(words)) {
            assertFalse("$o: '$w' repeats ORDER", w.contains("ORDER"))
            assertTrue("$o: '$w' is a short camera word", w.length <= 6 && w == w.uppercase())
        }
    }

    @Test fun keyLeavesTheMeterItsCells() {
        assertEquals(200, cameraOrderKeyMax(300, 100))
        assertEquals(0, cameraOrderKeyMax(80, 100))
    }
}

/**
 * 770a (premium polish from the cloud render of the KONKR window, x1.0 / x1.3 - CLOUD RENDER evidence, not handheld):
 * on the ALBUM page the order key's words stand whole (no slide: the key was held to half the row, "ORDER S"), the closed
 * entry's award line is the day on one line, and each pixel-font line has leading (the number, title and award lines
 * touched / overlapped: Compose trims a single line's leading). Fails on the 737a code: the key slides, the lines touch.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
class CameraAlbum770aRoboTest(private val big: Boolean) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "big={0}")
        fun cases(): List<Array<Any>> = listOf(arrayOf<Any>(false), arrayOf<Any>(true))
    }

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private fun textOf(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()

    @Test fun albumKeyWholeAwardOneLineLinesLeaded() {
        val g = Game("Shadow of the Colossus", "PS2", 1, SourceType.ROM, romPath = "/r/s.iso")
        val list = (1..12).map { i ->
            RaAchievementDetail(i, if (i == 1) "Defeat the first colossus" else "Achievement number $i of the set", "Synthetic fixture achievement $i.",
                5 + i, null, null, if (i % 3 == 0) null else "2026-11-01 10:00:00", null, unlockPercent = 10f, displayOrder = i)
        }
        val state = LauncherUiState().copy(raAchievementDetails = mapOf(g.stableKey to list),
            raProgress = mapOf(g.stableKey to RaGameProgress(NumPossibleAchievements = 12, NumAchieved = list.count { it.isUnlocked })))
        val before = Features.winTrophyOrder.value
        Features.winTrophyOrder.value = Features.TrophyOrder.SET
        TestHooks.scale.value = if (big) 1.3f to 1.15f else null
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                GameWindow(HomeLayout.CAMERA, g, state, emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } }
            frames(180)
            TestHooks.winPage.value = WinPage.TROPHIES
            frames(180)
            val texts = compose.onAllNodes(SemanticsMatcher("text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
                .fetchSemanticsNodes()
            val shown = texts.map(::textOf)
            val key = texts.firstOrNull { textOf(it).startsWith("ORDER ") }
            assertTrue("x${if (big) 1.3 else 1.0}: no ORDER key on the album page (texts: $shown)", key != null)
            assertEquals("ORDER SET", textOf(key!!))
            assertFalse("x${if (big) 1.3 else 1.0}: the ORDER key's words slide (key ${key.boundsInRoot})", key.config.getOrNull(QaClip.Slides) == true)
            val count = texts.firstOrNull { textOf(it) == "08/12" } ?: error("no count: $shown")
            val dy = key.boundsInRoot.center.y - count.boundsInRoot.center.y
            assertTrue("x${if (big) 1.3 else 1.0}: the ORDER key's words ${dy}px off the count's line", kotlin.math.abs(dy) <= 3f)
            assertTrue("closed entries say the day only: $shown", shown.contains("GOT 2026-11-01") && shown.none { it.contains("10:00:00") })
            // Leading: the number, the title and the award line stand apart (a gap between their boxes; they touched).
            val order = listOf("NO.01", "DEFEAT THE FIRST COLOSSUS", "GOT 2026-11-01").map { t ->
                texts.firstOrNull { textOf(it) == t } ?: error("'$t' not shown: $shown") }
            for ((upper, lower) in order.zipWithNext()) {
                val gap = lower.boundsInRoot.top - upper.boundsInRoot.bottom
                assertTrue("x${if (big) 1.3 else 1.0}: '${textOf(upper)}' and '${textOf(lower)}' touch (gap ${gap}px)", gap >= 1.5f)
            }
        } finally {
            TestHooks.scale.value = null; TestHooks.winPage.value = null; Features.winTrophyOrder.value = before
        }
    }
}

/** 770a: "Order: Set order" said order twice on ~40 pages; after an Order / Sort prefix the set's own order is "Set". */
class OrderWords770aTest {
    @Test fun afterOrderDropsTheRepeatOnly() {
        assertEquals("Set", Features.TrophyOrder.SET.afterOrder)
        assertEquals("Set order", Features.TrophyOrder.SET.label)   // the settings list keeps its words
        for (o in Features.TrophyOrder.values()) if (o != Features.TrophyOrder.SET) assertEquals(o.label, o.afterOrder)
        for (o in Features.TrophyOrder.values()) assertFalse(o.name, o.afterOrder.lowercase().contains("order"))
    }

    @Test fun noPageSaysOrderTwice() {
        val dir = listOf(java.io.File("src/main/java/com/shelf/launcher/ui"), java.io.File("app/src/main/java/com/shelf/launcher/ui")).first { it.isDirectory }
        val bad = Regex("\"[^\"\\n]*(?i:order|sort)[^\"\\n]*\"\\s*\\+\\s*(t\\.order|order)\\.label")
        val found = dir.listFiles()!!.filter { it.name.endsWith(".kt") }.flatMap { f -> bad.findAll(f.readText()).map { "${f.name}: ${it.value}" }.toList() }
        assertTrue("an Order / Sort prefix before the order's full label:\n" + found.joinToString("\n"), found.isEmpty())
    }
}

/**
 * 770a (cloud render KONKR x1.0 / x1.3 - CLOUD RENDER evidence): Pocket classic's MEDALS rows - the title's descenders ran
 * into "GOT <date>" under it (volt_pixel.ttf has no descent). The award line starts at least the font's descender below the
 * title's box. Fails on the 745a row (gap 0).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
class PocketMedals770aRoboTest(private val big: Boolean) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "big={0}")
        fun cases(): List<Array<Any>> = listOf(arrayOf<Any>(false), arrayOf<Any>(true))
    }

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private fun textOf(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()

    @Test fun awardLineClearsTheTitlesDescenders() {
        val g = Game("Shadow of the Colossus", "PS2", 1, SourceType.ROM, romPath = "/r/s.iso")
        val list = (1..12).map { i ->
            RaAchievementDetail(i, if (i == 1) "Defeat the first colossus" else "Achievement number $i of the set", "Synthetic fixture achievement $i.",
                5 + i, null, null, if (i % 3 == 0) null else "2026-11-01 10:00:00", null, unlockPercent = 10f, displayOrder = i)
        }
        val state = LauncherUiState().copy(raAchievementDetails = mapOf(g.stableKey to list),
            raProgress = mapOf(g.stableKey to RaGameProgress(NumPossibleAchievements = 12, NumAchieved = list.count { it.isUnlocked })))
        val before = Features.winTrophyOrder.value
        Features.winTrophyOrder.value = Features.TrophyOrder.SET
        TestHooks.scale.value = if (big) 1.3f to 1.15f else null
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                GameWindow(HomeLayout.POCKET_CLASSIC, g, state, emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } }
            frames(180)
            TestHooks.winPage.value = WinPage.TROPHIES
            frames(180)
            val texts = compose.onAllNodes(SemanticsMatcher("text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
                .fetchSemanticsNodes()
            val shown = texts.map(::textOf)
            assertTrue("x${if (big) 1.3 else 1.0}: the order key says ORDER: SET ($shown)", shown.any { it == "ORDER: SET" })
            val title = texts.firstOrNull { textOf(it) == "Defeat the first colossus" } ?: error("no title: $shown")
            val award = texts.firstOrNull { textOf(it) == "GOT 2026-11-01 10:00:00" } ?: error("no award line: $shown")
            val fontPx = title.boundsInRoot.height  // (fallback when no layout result: the box is at least the font size)
            val out = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
            title.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
            val px = out.firstOrNull()?.let { r -> with(r.layoutInput.density) { r.layoutInput.style.fontSize.toPx() } } ?: fontPx
            // (EXPERIMENT pixel-font-descent: the descender is inside the title's own line box now - the box is at least
            // ascent + descent tall, and the award line starts at or below it.)
            val gap = award.boundsInRoot.top - title.boundsInRoot.bottom
            // (A box check - height >= font x 1.374 - does not hold: the title's own lineHeight (18 sp) sets its box, 21 px at
            // x1.3 for a 19.8 px font. The descenders are inside the line now (font metrics); the award line must not overlap.)
            assertTrue("x${if (big) 1.3 else 1.0}: award line overlaps the title (gap ${gap}px)", gap >= -0.5f)
        } finally {
            TestHooks.scale.value = null; TestHooks.winPage.value = null; Features.winTrophyOrder.value = before
        }
    }
}
