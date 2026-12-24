package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.data.CardSize
import com.shelf.launcher.data.FocusPosition
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 821 (owner 24 Dec, Retroid Pocket Nova: "on the Voltcap row, games don't reach the end of the screen"): whenever there is a
 * game after the last card drawn, that card must reach the right edge of the screen - every row look, card size, resting place
 * and game you're on. Measures the real [GameDock]'s cards. CLOUD measurement, not hardware evidence.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
internal class RowReach821RoboTest(private val screen: String) {
    companion object {
        /** Nova 4:3, KONKR 3:2, RP Classic, Thor lower screen, Flip 2, Odin 16:9. */
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun screens() = listOf("640x480", "640x427", "620x540", "553x482", "698x393", "960x540")
        /** Enough for a screen full of the thinnest spines on both sides. */
        private const val N = 200
    }

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(object : org.junit.rules.ExternalResource() {
        override fun before() { val (w, h) = screen.split('x'); RuntimeEnvironment.setQualifiers("w${w}dp-h${h}dp-land-mdpi") }
    }).around(compose)

    private data class Case(val name: String, val look: CardLook, val pinned: Boolean = false, val focus: Int = 0)
    private var case by mutableStateOf<Case?>(null)
    private val games = (0 until N).map { Game("Game ${it + 1000}", "SNES", 1, SourceType.ROM, romPath = "/r/$it.sfc") }
    private val art = games.associate { it.stableKey to com.shelf.launcher.data.GameArt(gridUrl = "/r/none.png", heroUrl = null) }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private var host: android.view.View? = null
    /** The rightmost column where something of the row is drawn (every look alike: covers, spines, capsules, tiles), looking
     * at the lower part of the screen, under the name line; -1 = nothing at all. */
    private fun rightmostPixel(): Int {
        val v = host!!
        val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
        val y = (v.height * 0.9f).toInt()
        val line = IntArray(v.width).also { b.getPixels(it, 0, v.width, 0, y, v.width, 1) }
        b.recycle()
        return line.indexOfLast { it != 0xFF123456.toInt() }.let { if (it < 0) -1 else it + 1 }
    }

    @Test fun rowReachesTheRightEdge() {
        com.shelf.launcher.data.Features.warmUiStores()
        val looks = ArrayList<Pair<String, CardLook>>()
        for (size in CardSize.values()) {
            val b = CardLook(heightFraction = size.heightFraction, loopRow = false)
            looks += "wide/$size" to b
            looks += "covers/$size" to b.copy(focusedWide = false)
            looks += "capsules/$size" to b.copy(capsules = true)
            looks += "spines/$size" to b.copy(spines = true)
            looks += "tiles/$size" to b.copy(squareTiles = true, focusedWide = false)
        }
        for (n in 3..8) looks += "across$n" to CardLook(rowGames = n, loopRow = false)
        val cases = ArrayList<Case>()
        for ((n, l) in looks) for (f in listOf(0, 1, N / 2)) {
            cases += Case("$n left f=$f", l, focus = f)
            cases += Case("$n middle f=$f", l.copy(focusPosition = FocusPosition.CENTER), focus = f)
            cases += Case("$n endless f=$f", l.copy(loopRow = true), focus = f)
            if (l.focusedWide) cases += Case("$n first-wide f=$f", l, pinned = true, focus = f)
        }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val c = case
            host = androidx.compose.ui.platform.LocalView.current.rootView
            if (c != null) Box(Modifier.fillMaxSize().background(Color(0xFF123456)), contentAlignment = Alignment.BottomCenter) {
                androidx.compose.runtime.key(c.name) {
                    CompositionLocalProvider(LocalCardLook provides c.look, LocalPinnedFirstWide provides c.pinned) {
                        GameDock(games = games, art = art, focusedIndex = c.focus, lastPlayedAt = emptyMap(), raProgress = emptyMap(),
                            onFocus = {}, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {}, favorites = emptySet(),
                            onToggleFavorite = {}, artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS,
                            badgeNextToTitle = false, recentUnlocks = emptyList(), onCycleBadgeMode = {})
                    }
                }
            }
        }
        val width = screen.substringBefore('x').toFloat()
        val bad = ArrayList<String>()
        for (c in cases) {
            case = c; frames(8)
            val right = rightmostPixel()
            // (the art sits up to 4 dp inside its card)
            if (right < width - 6f) bad += "${c.name}: ends at $right of ${width.toInt()}"
        }
        println("rowreach $screen: ${cases.size} cases, ${bad.size} short")
        bad.forEach { println("rowreach $screen: $it") }
        assertTrue("$screen: ${bad.size} of ${cases.size} rows stop before the right edge:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
