package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Assume.assumeTrue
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

/** 847: a film of a game starting, its cover leaving its card (VOLTCAP_LAUNCHFILM=1 -> app/build/launch847/NNN.png). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w698dp-h393dp-land-hdpi")
class Launch847FilmRoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    @Test fun film() {
        assumeTrue(System.getenv("VOLTCAP_LAUNCHFILM") != null)
        val dir = File("build/launch847").apply { deleteRecursively(); mkdirs() }
        val art = File("build/realart").listFiles().orEmpty()
        val box = art.first { it.name.startsWith("box_Chrono") }.absolutePath
        val sna = art.first { it.name.startsWith("sna_Chrono") }.absolutePath
        val start = androidx.compose.runtime.mutableStateOf(false)
        lateinit var host: android.view.View
        compose.mainClock.autoAdvance = false
        fun frame() { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            val d = androidx.compose.ui.platform.LocalDensity.current.density
            com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER) {
                Box(Modifier.size(698.dp, 393.dp).background(Color(0xFF3C4A5C))) {
                    coil.compose.AsyncImage(box, null, Modifier.offset(40.dp, 210.dp).size(150.dp, 110.dp), contentScale = ContentScale.Crop)
                    if (start.value) LaunchAnimation(box, "Chrono Trigger", {}, heroUrl = sna, subtitle = "SNES", aspect = 150f / 110f, crop = true,
                        from = Rect(40f * d, 210f * d, 190f * d, 320f * d))
                }
            }
        }
        repeat(10) { frame(); Thread.sleep(40) }
        start.value = true
        repeat(44) { i ->
            if (i < 3) Thread.sleep(60)
            frame()
            if (i % 2 == 0) { val b = hardwareShot(host); File(dir, "%03d.png".format(i)).outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }
        }
    }
}
