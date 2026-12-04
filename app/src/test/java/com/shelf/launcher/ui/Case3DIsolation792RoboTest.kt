package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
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
 * 792 diagnosis (owner gallery findings G1 / G2: Rental shop, Cardboard box, Game shelf showed only some or none of their 3D cases):
 * twelve real games' Case3D in a plain row, nothing else around them. Reports which slots draw anything (non-background pixels) after
 * a long settle - if only some do here too, the gap is in Case3D itself (or in how this renderer draws it), not in the layouts.
 * Runs when asked (VOLTCAP_CASEDIAG=1, real art in build/realart). CLOUD RENDER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h300dp-land-mdpi")
internal class Case3DIsolation792RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun Modifier.androidx_offset(i: Int) = this.offset(x = (i * 78).dp)

    @Test fun twelveCasesDraw() {
        org.junit.Assume.assumeTrue(System.getenv("VOLTCAP_CASEDIAG") != null && File("build/realart/box_Chrono_Trigger.png").exists())
        Features.warmUiStores()
        val stems = listOf("Advance_Wars" to "GBA", "Castlevania_-_Symphony_of_the_Night" to "PS1", "Chrono_Trigger" to "SNES", "Final_Fantasy_VII" to "PS1",
            "Golden_Sun" to "GBA", "Metal_Gear_Solid" to "PS1", "Metroid_Fusion" to "GBA", "Sonic_The_Hedgehog_2" to "Genesis", "Super_Mario_64" to "N64",
            "Super_Mario_World" to "SNES", "Super_Metroid" to "SNES", "Legend_of_Zelda_The_-_The_Minish_Cap" to "GBA")
        val games = stems.mapIndexed { i, (s, p) -> Game(s.replace('_', ' '), p, 1, SourceType.ROM, romPath = "/r/$i.rom") }
        var host: android.view.View? = null
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            // (as Rental shop places them: every case a sibling at the origin, moved by its graphics layer, zIndex 1)
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                games.forEachIndexed { i, g ->
                    androidx.compose.runtime.key(i) {
                        val byLayer = System.getenv("VOLTCAP_CASEDIAG") == "layer"
                        Box(Modifier.size(78.dp, 110.dp).zIndex(1f).then(
                            if (byLayer) Modifier.graphicsLayer { translationX = i * 78f * density; alpha = 0.9f }
                            else Modifier.androidx_offset(i)
                        )) {
                            Case3D(g, File("build/realart/box_${stems[i].first}.png").absolutePath, null, 0f, case3dAspect(g, false), Modifier.fillMaxSize(), pitch = 2f, realFront = true, fill = 1f)
                        }
                    }
                }
            }
        }
        repeat(40) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)); Thread.sleep(60) }
        val v = host!!
        val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
        java.io.FileOutputStream(File(File("build").apply { mkdirs() }, "case3d_isolation.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        val drawn = games.indices.map { i ->
            var lit = 0
            for (x in (i * 78 + 4) until (i * 78 + 74) step 2) for (y in 4 until 106 step 2) if ((b.getPixel(x, y) and 0xFFFFFF) != 0) lit++
            lit
        }
        println("CASE3D-ISOLATION lit pixels per slot: " + games.indices.joinToString { "${games[it].name.take(12)}=${drawn[it]}" })
    }
}
