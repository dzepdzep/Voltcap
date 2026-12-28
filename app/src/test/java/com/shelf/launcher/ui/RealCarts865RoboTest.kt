package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * 865 (owner, 28 Dec: "see if any of the real cartridges need some polishing as well"): photographs of real cartridges as the app draws
 * a game's own photo (RealMediaPicture) - front, turned (35, 80, 145 degrees) and back. VOLTCAP_REALCARTS=<folder with cut-out pictures
 * and list.txt: "name console"> (never committed: other people's photographs) -> app/build/realcarts865/<name>.png. CLOUD RENDER.
 */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w900dp-h200dp-land-xhdpi")
internal class RealCarts865RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val folder = System.getenv("VOLTCAP_REALCARTS")

    /** A game file with a proper Game Boy header (dual-mode or colour-only), as a real library has. */
    private fun romOf(l: List<String>): String {
        val f = File("build/realcarts865/roms/${l[0]} (USA).${l[1].lowercase()}").apply { parentFile!!.mkdirs() }
        if (!f.exists()) {
            val h = ByteArray(0x200); l.getOrNull(2)?.let { h[0x143] = it.toInt(16).toByte() }
            var x = 0; for (i in 0x134..0x14C) x = (x - (h[i].toInt() and 0xFF) - 1) and 0xFF
            h[0x14D] = x.toByte(); f.writeBytes(h)
        }
        return f.absolutePath
    }

    @Test fun sheet() {
        assumeTrue(folder != null)
        com.shelf.launcher.data.Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val ctx = org.robolectric.RuntimeEnvironment.getApplication()
        com.shelf.launcher.data.RomHeaders.init(ctx)
        val loader = coil.ImageLoader.Builder(ctx).build()
        com.shelf.launcher.data.ArtStorage::class.java.getDeclaredField("installed").apply { isAccessible = true }.set(null, loader)
        coil.Coil.setImageLoader(loader)
        val list = File(folder!!, "list.txt").readLines().filter { it.isNotBlank() }.map { it.split(' ') }
        var host: android.view.View? = null
        var at by mutableIntStateOf(0)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Column(Modifier.fillMaxSize().background(Color(0xFF4A5160)).padding(6.dp)) {
                val (name, console) = list[at]; val rom = romOf(list[at])
                androidx.compose.runtime.key(name) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        for (y in listOf(0f, 35f, 80f, 145f, 180f)) Box(Modifier.size(176.dp, 180.dp).padding(4.dp), contentAlignment = Alignment.Center) {
                            ProvidePieceTurn(PieceTurn({ y }, 12f)) { RealMediaPicture(File(folder, "$name.png").absolutePath, false, Modifier.size(150.dp, 160.dp), console, rom) }
                        }
                    }
                }
            }
        }
        val out = File("build/realcarts865").apply { mkdirs() }
        for (i in list.indices) {
            at = i
            repeat(5) {
                repeat(24) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
                Thread.sleep(120)
            }
            java.io.FileOutputStream(File(out, "${list[i][0]}.png")).use { hardwareShot(host!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    /** A photo with empty room round it (a red piece, 100 x 120 in a 200 x 200 sheet) seen from the front: drawn, and as big as its place. */
    @Test fun aPhotoWithEmptyRoomFillsItsPlaceFromTheFront() = front(turned = false)

    /** The same inside a flip that is at rest (the Carousel's "Flip"). */
    @Test fun aPhotoIsThereWhileItsFlipIsAtRest() = front(turned = true)

    private fun front(turned: Boolean) {
        val ctx = org.robolectric.RuntimeEnvironment.getApplication()
        val loader = coil.ImageLoader.Builder(ctx).build()
        com.shelf.launcher.data.ArtStorage::class.java.getDeclaredField("installed").apply { isAccessible = true }.set(null, loader)
        coil.Coil.setImageLoader(loader)
        val f = File("build/realcarts865/sheet.png").apply { parentFile!!.mkdirs() }
        val b = android.graphics.Bitmap.createBitmap(200, 200, android.graphics.Bitmap.Config.ARGB_8888)
        for (y in 20 until 140) for (x in 10 until 110) b.setPixel(x, y, android.graphics.Color.RED)
        java.io.FileOutputStream(f).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        var host: android.view.View? = null
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                val piece = @androidx.compose.runtime.Composable { RealMediaPicture(f.absolutePath, false, Modifier.size(150.dp, 180.dp), "GBC", null) }
                if (turned) ProvidePieceTurn(PieceTurn({ 0f }, 12f)) { piece() } else piece()
            }
        }
        fun red(): Int { val s = hardwareShot(host!!); var n = 0; for (y in 0 until 360 step 4) for (x in 0 until 300 step 4) { val c = s.getPixel(x, y); if ((c shr 16 and 255) > 90 && (c shr 8 and 255) < 90) n++ }; return n }
        var share = 0f
        for (t in 0 until 12) {
            repeat(12) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
            Thread.sleep(60)
            share = red() / (90f * 75f); if (share > 0.85f) break
        }
        org.junit.Assert.assertTrue("the front fills its place ($share)", share > 0.85f)
    }
}
