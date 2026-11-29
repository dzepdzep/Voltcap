package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 776 (owner 29 Nov: "audit GB, GBC, GBA separately against reliable physical references ... front / side / three-quarter
 * before / after comparisons"): a review sheet of the drawn Game Boy family shells as they are - front (0°), three-quarter
 * (35°), side (80°) and back (180°), each turned as a solid piece (PieceTurn, the home screens' own path). CLOUD RENDER only;
 * runs when asked: VOLTCAP_GBSHEET=1 ... --tests '*GbFamilySheet776*' -> app/build/gbsheet/gb_family.png
 */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w900dp-h640dp-land-mdpi")
internal class GbFamilySheet776RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() {
        org.junit.Assume.assumeTrue("review sheet: VOLTCAP_GBSHEET=1 only", System.getenv("VOLTCAP_GBSHEET") != null)
        com.shelf.launcher.data.Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
    }
    private var host: android.view.View? = null

    @Test fun sheet() {
        val shells = listOf("gb" to "GB", "gbc_dual" to "GBC", "gbc" to "GBC", "gba" to "GBA")
        val yaws = listOf(0f, 35f, 80f, 180f)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Column(Modifier.background(Color(0xFF2A2D33)).padding(8.dp)) {
                Row { Box(Modifier.size(110.dp, 18.dp)); yaws.forEach { y -> Text("${y.toInt()}°", color = Color.White, fontSize = 12.sp, modifier = Modifier.size(190.dp, 18.dp)) } }
                for ((id, console) in shells) Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(id, color = Color.White, fontSize = 12.sp, modifier = Modifier.size(110.dp, 20.dp))
                    for (y in yaws) Box(Modifier.size(190.dp, 146.dp).padding(8.dp), contentAlignment = Alignment.Center) {
                        ProvidePieceTurn(PieceTurn({ y }, 12f)) {
                            PhysicalMedia(MediaShell.of(console)!!, null, Modifier.size(150.dp, 130.dp),
                                platform = "$SHELL_PREFIX$id|$console", title = "Sample Quest")
                        }
                    }
                }
            }
        }
        repeat(120) {
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
        }
        val v = host!!
        val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888)
        v.draw(android.graphics.Canvas(b))
        val dir = java.io.File("build/gbsheet").apply { mkdirs() }
        java.io.FileOutputStream(java.io.File(dir, "gb_family.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
}
