package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.SortMode
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.contrastRatio
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * 843: what the AYN Thor found in qa-842-b28664d (D627 - D629, D631), looked for in every layout it can happen in. CLOUD (Robolectric);
 * VOLTCAP_WINDOWS=1 also writes the pictures to app/build/thor843/.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h540dp-land-mdpi")
internal class ThorFixes843RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val pictures = System.getenv("VOLTCAP_WINDOWS") != null
    private var layout by mutableStateOf(HomeLayout.CLASSIC)

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    @org.junit.Before fun warm() { Features.warmUiStores(); Features.windowsFollowLayout.value = true; compose.mainClock.autoAdvance = false }
    @org.junit.After fun putBack() { Features.windowsFollowLayout.value = Features.windowsFollowLayout.default; MotionPrefs.layout = HomeLayout.CLASSIC }

    private fun go(l: HomeLayout, n: Int = 40) { MotionPrefs.layout = l; layout = l; frames(n) }
    private fun save(b: Bitmap, name: String) { if (pictures) File("build/thor843").let { it.mkdirs(); java.io.FileOutputStream(File(it, "$name.png")).use { o -> b.compress(Bitmap.CompressFormat.PNG, 100, o) } } }
    private fun dialog(): Bitmap = hardwareShot(org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView)
    /** The colour most of the picture is made of, left to right through the middle rows of a window. */
    private fun ground(b: Bitmap): Color {
        val n = HashMap<Int, Int>()
        for (y in b.height * 4 / 10 until b.height * 7 / 10 step 3) for (x in b.width * 45 / 100 until b.width * 70 / 100 step 3) n.merge(b.getPixel(x, y), 1, Int::plus)
        return Color(n.maxByOrNull { it.value }!!.key)
    }

    /** D627: Sort games stayed the theme's brown window in every layout. */
    @Test fun theMenusWearTheLayoutsWindow() {
        var want: ChannelWindowTokens? = null
        compose.setContent { key(layout) { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = AppTheme.EMBER) {
            want = rememberWindowTokens(WindowLook.current())
            SortDialog("SNES", null, SortMode.NAME, false, {}, {}, {}, {})
        } } }
        val bad = ArrayList<String>()
        for (l in listOf(HomeLayout.TERMINAL, HomeLayout.ARCADE, HomeLayout.BUBBLES, HomeLayout.CARDS, HomeLayout.MAGAZINE, HomeLayout.CHAN, HomeLayout.CINEMA, HomeLayout.HERO)) {
            go(l); val b = dialog(); save(b, "sort_$l")
            val g = ground(b); val s = want!!.colors.surface
            if (kotlin.math.abs(g.luminance() - s.luminance()) > 0.12f || kotlin.math.abs(g.red - g.blue - (s.red - s.blue)) > 0.1f) bad += "$l: the window is $g, its layout's is $s"
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    private fun ach(i: Int) = RaAchievementDetail(i, "Achievement $i", "Do the thing number $i.", 5 * i, null, null, if (i <= 4) "2026-01-01 10:00:00" else null, null,
        unlockPercent = listOf(70f, 30f, 17f, 7f, 2f)[i % 5], displayOrder = i)

    /** D628: rarity words and the meter on a pale window. */
    @Test fun achievementsReadOnAPaleWindow() {
        var lit = Color.White; val tones = HashMap<String, Color>(); var c: com.shelf.launcher.ui.theme.ShelfColors? = null; var empty = Color.White; var rim = Color.White
        compose.setContent { key(layout) { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = AppTheme.EMBER) { WindowColors(WindowLook.current()) {
            c = com.shelf.launcher.ui.theme.ShelfTheme.colors
            lit = com.shelf.launcher.ui.theme.ShelfTheme.accent.copy(alpha = 0.28f)
            for (r in AchRarity.entries) tones[r.label] = r.color.onWindow(over = lit)
            empty = inkTint(0.06f).compositeOver(inkTint(0.08f).compositeOver(c!!.surface)); rim = inkTint(0.35f).compositeOver(c!!.surface)
        }
            if (pictures) AchievementListDialog(Game("Game 1", "SNES", 1, SourceType.ROM, romPath = "/r/1.sfc"), (1..10).map(::ach), false, {})
        } } }
        val bad = ArrayList<String>(); var pale = 0
        for (l in HomeLayout.entries) {
            go(l, 6); val s = c!!.surface
            if (pictures && l in listOf(HomeLayout.BUBBLES, HomeLayout.CARDS, HomeLayout.MAGAZINE, HomeLayout.TERMINAL)) { frames(60); save(dialog(), "ach_$l") }
            if (s.luminance() <= 0.5f) { 
                // (844: left alone where they read on the lit row too, else lightened until they do)
                val row = lit.compositeOver(s)
                for (r in AchRarity.entries) { val v = tones.getValue(r.label)
                    if (v != r.color && minOf(contrastRatio(r.color, row), contrastRatio(r.color, s), contrastRatio(r.color, c!!.surfaceRaised)) >= DARK_TONE) bad += "$l: ${r.label} changed on a dark window"
                    if (contrastRatio(v, row) < 3f) bad += "$l: ${r.label} on a lit row ${"%.2f".format(contrastRatio(v, row))}" }
                continue }
            pale++
            for ((k, v) in tones) { val r = contrastRatio(v, s); if (r < 4.5f) bad += "$l: $k ${"%.2f".format(r)}" }
            contrastRatio(empty, s).let { if (it < 1.35f) bad += "$l: empty cells ${"%.2f".format(it)}" }
            contrastRatio(rim, s).let { if (it < 3f) bad += "$l: the meter's outline ${"%.2f".format(it)}" }
        }
        assertTrue("no pale window at all", pale >= 3)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** D629 (a lit row's small words) and D631 (the name on a missing cover), in every layout's lower screen. */
    @Test fun litRowsAndMissingCoversReadOnTheLowerScreen() {
        val games = (1..6).map { Game("Game %02d".format(it), "SNES", 1, SourceType.ROM, romPath = "/r/$it.sfc") }
        var look: LowerLook? = null; var host: android.view.View? = null
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = AppTheme.EMBER) {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            val l = lowerLookFor(layout, resumed = false); look = l
            Column {
                Box(Modifier.size(200.dp, 40.dp).drawBehind { drawRect(l.base); drawRect(l.panel); drawRect(l.btnOnFill) })
                Box(Modifier.size(553.dp, 482.dp)) { key(layout) { CompositionLocalProvider(LocalOnSecondScreen provides true) {
                    val st = LauncherUiState(games = games, appearance = AppearanceSettings(homeLayout = layout))
                    LowerHalfScreen(StyleCtx(st, st.visibleGames, 0, emptyMap(), emptyList(), StyleActions({}, {}, {}, {}, {}, {}, {}, {}, {}), st.appearance.cardArtFor(layout), true, listOf(StyleStop(null, null, "All", null)), 0, "All"))
                } } }
            }
        } }
        val bad = ArrayList<String>()
        for (l in HomeLayout.entries.filter { it != HomeLayout.CUSTOM }) {
            go(l, 8); val b = hardwareShot(host!!); val k = look!!; val on = k.onLit()
            for (y in listOf(20)) { val f = Color(b.getPixel(100, y))
                for ((w, i) in listOf("title" to on.ink, "small" to on.muted, "points" to on.accent)) contrastRatio(i.compositeOver(f), f).let { if (it < 2.9f) bad += "$l: a lit row's $w at $y ${"%.2f".format(it)}" } }
            // (844, D633: a lit key's own word, at its top, middle and foot - its fill is often two tones)
            for (y in listOf(3, 20, 36)) { val f = Color(b.getPixel(100, y)); contrastRatio(k.btnOnInk.compositeOver(f), f).let { if (it < 3f) bad += "$l: a lit key's word at $y ${"%.2f".format(it)}" } }
            if (k.ink.luminance() < 0.5f) {
                contrastRatio(k.ink, androidx.compose.ui.graphics.lerp(k.base, k.ink, 0.14f)).let { if (it < 4.5f) bad += "$l: a missing cover's name ${"%.2f".format(it)}" }
                save(Bitmap.createBitmap(b, 0, 40, 553, 482), "nocover_$l")
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
