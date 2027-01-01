package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.contrastRatio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
 * 838 (owner: "every existing window, popup, dialog ... must inherit the active layout's visual identity"): with "Windows
 * follow the home layout" on, EVERY layout gives general windows (Settings, the shared dialogs, the Save vault) a look -
 * the 17 that had a family keep it, the rest get one made from their own game window (WindowLook.Style.LAYOUT).
 *
 * For every layout: it has a style (Layout Studio alone keeps the plain window); a made family reads - writing at least
 * 7:1 on its ground and 4.5:1 on raised panels, muted writing 4.5:1, the accent 3:1, the words on the accent 4.5:1.
 * With the switch off nothing changes. 841: the switch is on by default; a layout that wears the theme keeps the theme's grounds.
 *
 * VOLTCAP_WINDOWS=1 also writes a sample window per layout to app/build/windows838/ - CLOUD RENDER, not hardware evidence.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class WindowFamilies838RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val pictures = System.getenv("VOLTCAP_WINDOWS")
    private var layout by mutableStateOf<HomeLayout?>(null)
    private var host: android.view.View? = null
    private var tokens: ChannelWindowTokens? = null
    private var style = WindowLook.Style.OWN
    private var corner = 0.dp

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    @org.junit.Before fun warm() { Features.warmUiStores(); Features.windowsFollowLayout.value = true }
    @org.junit.After fun putBack() { Features.windowsFollowLayout.value = Features.windowsFollowLayout.default; MotionPrefs.layout = HomeLayout.CLASSIC }

    @androidx.compose.runtime.Composable
    private fun Sample(l: HomeLayout) {
        host = androidx.compose.ui.platform.LocalView.current.rootView
        com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = AppTheme.EMBER) {
            androidx.compose.runtime.key(l) {
                val st = WindowLook.current()
                style = st
                tokens = if (st.colored) rememberWindowTokens(st) else null
                corner = WindowLook.corner(st, 24.dp, false, false, WindowLook.layoutCorner())
                Box(Modifier.fillMaxSize().padding(0.dp), contentAlignment = Alignment.TopStart) {
                    Box(Modifier.size(480.dp, 330.dp).padding(10.dp).windowFrame(st, androidx.compose.foundation.shape.RoundedCornerShape(corner))) {
                        WindowColors(st) {
                            Column(Modifier.padding(16.dp)) {
                                SectionLabel(l.label)
                                MutedNote("A window opened on this layout: its ground, writing, accent, frame and corner.")
                                Spacer(Modifier.height(8.dp))
                                SwitchRow(Icons.Filled.Cloud, "Sync saves", "Keeps this game's saves in the cloud.", true, {})
                                Spacer(Modifier.height(6.dp))
                                MenuRow(Icons.Filled.Settings, "Game options", "Emulator, controls, screens") {}
                                Spacer(Modifier.height(8.dp))
                                ChipFlow { Chip("Chosen", accent = true) {}; Chip("Another", accent = false) {}; Chip("Third", accent = false) {} }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test fun everyLayoutGivesItsWindowsALookThatReads() {
        compose.mainClock.autoAdvance = false
        compose.setContent { layout?.let { Sample(it) } }
        val bad = ArrayList<String>()
        val dir = File("build/windows838")
        for (l in HomeLayout.entries) {
            MotionPrefs.layout = l; layout = l; frames(10)
            if (l == HomeLayout.CUSTOM) { assertEquals(WindowLook.Style.OWN, style); continue }
            if (style == WindowLook.Style.OWN) bad += "$l: no look"
            val t = tokens
            if (style == WindowLook.Style.LAYOUT) {
                assertNotNull("$l", t)
                val c = t!!.colors
                fun need(what: String, a: Color, b: Color, min: Float) { val r = contrastRatio(a, b); if (r < min - 0.05f) bad += "$l: $what ${"%.2f".format(r)} : 1 (needs $min)" }
                need("writing on the ground", c.textPrimary, c.surface, 7f); need("writing on a raised panel", c.textPrimary, c.surfaceRaised, 4.5f)
                need("muted writing", c.textMuted, c.surface, 4.5f); need("muted writing on a raised panel", c.textMuted, c.surfaceRaised, 4.5f)
                need("the accent", c.accent, c.surface, 3f); need("words on the accent", t.onAccent, c.accent, 4.5f)
                if ((c.surface.luminance() > 0.5f) != t.light) bad += "$l: a ${if (t.light) "pale" else "dark"} family on the wrong ground"
                if (corner < 2.dp || corner > 26.dp) bad += "$l: corner $corner"
            }
            if (pictures != null) {
                frames(20); dir.mkdirs()
                val v = host!!; val full = hardwareShot(v); val d = v.resources.displayMetrics.density
                val b = android.graphics.Bitmap.createBitmap(full, 0, 0, (480 * d).toInt().coerceAtMost(full.width), (330 * d).toInt().coerceAtMost(full.height))
                java.io.FileOutputStream(File(dir, "${l.name}.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun theSeedAndTheSwitch() {
        // off: no layout changes a window; on: the families that existed stay, the rest get their own, Layout Studio none
        for (l in HomeLayout.entries) assertEquals("$l", WindowLook.Style.OWN, WindowLook.styleFor(l, false))
        assertEquals(WindowLook.Style.CHANNEL, WindowLook.styleFor(HomeLayout.CHAN, true)); assertEquals(WindowLook.Style.SHELF, WindowLook.styleFor(HomeLayout.STACKS, true))
        // (845: a layout with a paper of its own hands it to its popups)
        for (l in listOf(HomeLayout.SHOP, HomeLayout.BOX, HomeLayout.CRATE, HomeLayout.STORAGE, HomeLayout.DISCS, HomeLayout.SHELF)) assertEquals("$l", WindowLook.Style.LAYOUT, WindowLook.styleFor(l, true))
        assertEquals(WindowLook.Style.LAYOUT, WindowLook.styleFor(HomeLayout.TV, true)); assertEquals(WindowLook.Style.LAYOUT, WindowLook.styleFor(HomeLayout.TERMINAL, true))
        assertEquals(1, HomeLayout.entries.count { WindowLook.styleFor(it, true) == WindowLook.Style.OWN })
        assertTrue("841: on unless you turned it off (the owner's decision)", Features.windowsFollowLayout.default)
        // 841: a layout without a paper wears the theme - its windows stand on the theme's own grounds where they suit its ink
        val theme = Triple(Color(0xFF101820), Color(0xFF182430), Color(0xFF243444))
        val worn = layoutWindowSeedOf(null, Color.White, Color(0xFFB0B0B0), Color(0xFF33AAFF), null, 12.dp, theme = theme)
        assertEquals(theme.second, worn.surface); assertEquals(theme.first, worn.bg); assertEquals(theme.third, worn.raised)
        val t = layoutWindowTokens(worn).colors
        assertEquals(theme.first, t.background); assertEquals(theme.second, t.surface); assertEquals(theme.third, t.surfaceRaised)
        val ownPaper = layoutWindowSeedOf(Color(0xFFFFF8E7), Color(0xFF221100), Color(0xFF665544), Color(0xFFCC2200), null, 6.dp, theme = theme)
        assertEquals("its own paper comes first", Color(0xFFFFF8E7), ownPaper.surface); assertEquals(null, ownPaper.bg)
        val paleLook = layoutWindowSeedOf(null, Color(0xFF111111), Color(0xFF555555), Color(0xFF0055CC), null, 6.dp, theme = theme)
        assertTrue("a dark theme is no ground for a pale look's dark writing", paleLook.surface.luminance() > 0.8f && paleLook.bg == null)
        // the seed: dark ink = a pale look on its own paper; a paper that fights the ink is not used; a see-through one is laid on the ground
        val pale = layoutWindowSeedOf(Color(0xFFFFF8E7), Color(0xFF221100), Color(0xFF665544), Color(0xFFCC2200), Color(0xFF884400), 6.dp)
        assertTrue(pale.light); assertEquals(Color(0xFFFFF8E7), pale.surface); assertEquals(Color(0xFF884400), pale.edge)
        val fights = layoutWindowSeedOf(Color(0xFF101010), Color(0xFF221100), Color(0xFF665544), Color(0xFFCC2200), null, 6.dp)
        assertTrue(fights.light && fights.surface.luminance() > 0.8f)
        val dark = layoutWindowSeedOf(null, Color.White, Color(0xFFB0B0B0), Color(0xFF33FF66), null, 0.dp)
        assertFalse(dark.light); assertTrue(dark.surface.luminance() < 0.05f)
        val veil = layoutWindowSeedOf(Color(0x80000000), Color.White, Color(0xFFB0B0B0), Color(0xFF33FF66), null, 0.dp)
        assertEquals(1f, veil.surface.alpha, 0f)
        // the corner: the layout's own, between a hair and the plain window's; square pixel corners win
        assertEquals(26.dp, WindowLook.corner(WindowLook.Style.LAYOUT, 24.dp, false, false, 40.dp)); assertEquals(2.dp, WindowLook.corner(WindowLook.Style.LAYOUT, 24.dp, false, false, 0.dp))
        assertEquals(18.dp, WindowLook.corner(WindowLook.Style.LAYOUT, 24.dp, true, false, 40.dp)); assertEquals(0.dp, WindowLook.corner(WindowLook.Style.LAYOUT, 0.dp, false, true, 12.dp))
        // the typewriter face: the same sizes, only the face
        val type = androidx.compose.material3.Typography(); val mono = type.inMono()
        assertEquals(androidx.compose.ui.text.font.FontFamily.Monospace, mono.bodyMedium.fontFamily); assertEquals(type.bodyMedium.fontSize, mono.bodyMedium.fontSize)
        assertEquals(type.titleLarge.lineHeight, mono.titleLarge.lineHeight)
        assertTrue(layoutWindowSeedOf(null, Color.White, Color.Gray, Color.Green, null, 0.dp, mono = true).mono)
    }
}
