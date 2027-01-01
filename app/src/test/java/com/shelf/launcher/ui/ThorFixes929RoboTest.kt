package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SecondMusicLayout
import com.shelf.launcher.data.SecondPage
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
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
import java.time.Duration

/** 929: what the AYN Thor found and measured with qa-924-c4f3442 (D995, D996, D137). CLOUD (Robolectric), not hardware evidence. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w620dp-h516dp-land-xhdpi")
internal class ThorFixes929RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    @org.junit.Before fun warm() { Features.warmUiStores(); DerivedArt.clear() }

    /** D996: the Lyrics stage (the default music page) with nothing playing: the record and the own music apps, not one line in an empty page. */
    @Test fun theStageAtRestHasTheRecord() {
        compose.mainClock.autoAdvance = false
        compose.setContent { ShelfLauncherTheme(appearance = AppearanceSettings()) { Box(Modifier.size(600.dp, 400.dp)) {
            SecondScreenHome(
                info = SecondHomeGame(null, null, null, null, null, null, null, null, false, null, emptyList()), page = SecondPage.MUSIC, onPage = {}, nowPlaying = null,
                onPlayPause = {}, onNext = {}, onPrevious = {}, onSeek = {}, videoSound = false, onNeedMetadata = {}, onNeedVideo = {}, showDock = false, dockApps = emptyList(),
                allApps = listOf(Game("My Player", "ANDROID", 1, SourceType.APP, packageName = "com.spotify.music")), onLaunchApp = {}, onDockChange = {}, onOpenSettings = {},
                options = SecondScreenOptions(musicLayout = SecondMusicLayout.STAGE)
            )
        } } }
        frames(20); repeat(20) { Thread.sleep(15); frames(2) }
        assertEquals("the heading beside the record", 1, compose.onAllNodes(hasText("Nothing playing")).fetchSemanticsNodes().size)
        assertEquals("the one line of before", 0, compose.onAllNodes(hasText("Nothing playing. Start", substring = true)).fetchSemanticsNodes().size)
        assertEquals("talk of a beat without a song", 0, compose.onAllNodes(hasText("Simulated beat", substring = true)).fetchSemanticsNodes().size)
    }

    private fun print(): Bitmap = Bitmap.createBitmap(120, 600, Bitmap.Config.ARGB_8888).also { b ->
        b.eraseColor(0xFF2244AA.toInt()); android.graphics.Canvas(b).drawRect(0f, 0f, 120f, 150f, android.graphics.Paint().apply { color = 0xFFEE3311.toInt() })
    }

    /** D137: a finished side is not a changeable picture any more, and a case takes the same colours from it. */
    @Test fun aFinishedSideIsHandedOverOnceWithItsColours() {
        val made = print(); val before = CaseLook.of(CaseCatalog.forGame(Game("A", "SNES", 1, SourceType.ROM, romPath = "/r/a.sfc")), CASE_CARD, made, made)
        var kept: Bitmap? = null
        kotlin.concurrent.thread { kept = onGpu(made) }.join()
        assertFalse("still a changeable picture: pinned and sent again on every frame", kept!!.isMutable)
        val after = CaseLook.of(CaseCatalog.forGame(Game("A", "SNES", 1, SourceType.ROM, romPath = "/r/a.sfc")), CASE_CARD, kept, kept)
        for (f in CaseLook::class.java.declaredFields.filter { it.type == Int::class.javaPrimitiveType && !java.lang.reflect.Modifier.isStatic(it.modifiers) }) { f.isAccessible = true
            assertEquals("the case's ${f.name}", "%08x".format(f.getInt(before)), "%08x".format(f.getInt(after))) }
        assertEquals("the Cardboard box's body colour", BoxCaseDraw.average(print()), BoxCaseDraw.average(kept!!))
    }

    /** The painted case sides in their store: kept, drawn from there, and not changeable. */
    @Test fun thePaintedSideInItsStore() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        var b: Bitmap? = null
        kotlin.concurrent.thread { b = DerivedArt.named("caseSide|test") { CaseSpines.paint(ctx, "SNES", CaseCatalog.regionOf("A (USA)"), "A Game", 90, null, null)!! } }.join()
        assertFalse(b!!.isMutable); assertFalse(b!!.isRecycled)
        assertNotNull(DerivedArt.peekNamed<Bitmap>("caseSide|test"))
        kotlin.concurrent.thread { SmallFronts.note("small|test", b!!) }.join()
        assertNotNull("a small copy can still be made of it", SmallFronts.peek("small|test"))
    }

    /** D995: Stats without any sessions: the card stood against the row of numbers. */
    @Test @Config(qualifiers = "w960dp-h540dp-land-mdpi") fun theEmptyStatsCardHasItsGap() {
        compose.setContent { ShelfLauncherTheme(appearance = AppearanceSettings()) { Column(Modifier.size(900.dp, 530.dp)) { StatsContent(emptyList(), emptyMap(), emptyList()) } } }
        compose.waitForIdle()
        val tile = compose.onNode(hasText("Games played"), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val words = compose.onNode(hasText("Play something and it shows up here", substring = true), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue("numbers end at ${tile.bottom}, the card's words start at ${words.top}", words.top - tile.bottom >= 112f) // (the value under the label and the card's own air are 106; the gap comes on top)
    }
}
