package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.NewsFeed
import com.shelf.launcher.data.NewsItem
import com.shelf.launcher.data.RowInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** 893 (D900, Flip 2): a sideways swipe on the news card opened the article. It turns to the next headline; a tap still opens. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class NewsSwipe893RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val app get() = shadowOf(androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>())

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun texts(): List<String> {
        val out = ArrayList<String>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) { n.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text }; n.children.forEach(::walk) }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return out
    }
    private fun headline() = texts().firstOrNull { it.startsWith("Headline") }

    @Test fun aSwipeTurnsTheHeadlineAndATapOpensIt() {
        Features.warmUiStores()
        val now = System.currentTimeMillis()
        NewsFeed.seed("timeextension", (0..2).map { NewsItem("Headline $it", "https://news.test/$it", "Time Extension", now - it * 3_600_000L) })
        compose.mainClock.autoAdvance = false
        compose.setContent {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                Box(Modifier.size(500.dp, 120.dp).testTag("card")) { RowInfoPanel(RowInfo.NEWS, null, null, null, setOf("timeextension"), padStart = false, padEnd = false) }
            }
        }
        repeat(20) { frames(3); Thread.sleep(10) }
        assertEquals("Headline 0", headline())
        fun swipe(dx: Float) {
            compose.onNodeWithTag("card").performTouchInput { down(Offset(220f, 40f)); repeat(6) { advanceEventTime(16); moveBy(Offset(dx / 6, 0f)) }; up() }
            frames(40)
        }
        swipe(-120f)
        assertNull("a swipe opened the article", app.nextStartedActivity)
        assertEquals("Headline 1", headline())
        swipe(120f)
        assertEquals("Headline 0", headline())
        assertNull(app.nextStartedActivity)
        compose.onNodeWithTag("card").performTouchInput { down(Offset(220f, 40f)); advanceEventTime(40); moveBy(Offset(3f, 1f)); up() }
        frames(4)
        assertEquals("https://news.test/0", app.nextStartedActivity?.dataString)
    }
}
