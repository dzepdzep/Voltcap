package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.shelf.launcher.SpecialFilter
import com.shelf.launcher.data.CATEGORY_PART_LAYOUTS
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.NameBackdrop
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** 956: the category's sign on the homes that don't name it themselves. Picture: app/build/sign956/<dark|pale>.png (CLOUD RENDER). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h560dp-land-xhdpi")
internal class CategorySign956RoboTest {
    private val compose = oneThreadComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private val homes = CATEGORY_PART_LAYOUTS.filter { it != HomeLayout.TV } + listOf(HomeLayout.CHAN, HomeLayout.CASEFLOW, HomeLayout.SPOT, HomeLayout.LIVE, HomeLayout.BAR, HomeLayout.CUBE, HomeLayout.SHELF, HomeLayout.ARCADE, HomeLayout.BOX)
    private val stops = listOf(StyleStop(null, null, "", null) to "All games", StyleStop(null, "GBA", "", null) to "Game Boy Advance",
        StyleStop(SpecialFilter.FAVORITES, null, "", null) to "Favorites", StyleStop(null, "SNES", "", null) to "Super Nintendo Entertainment System")

    private fun sheet(pale: Boolean) {
        val widths = HashMap<String, Float>()
        var view: android.view.View? = null
        compose.setContent {
            view = androidx.compose.ui.platform.LocalView.current
            ShelfLauncherTheme {
                Box(Modifier.fillMaxSize().background(if (pale) Brush.verticalGradient(listOf(Color(0xFFF4F6F9), Color(0xFFDDE3EA))) else Brush.horizontalGradient(listOf(Color(0xFF2A4A86), Color(0xFFD98A4A))))) {
                    Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        homes.filter { !pale || it == HomeLayout.CHAN || it == HomeLayout.HERO_TILES || it == HomeLayout.LIVE }.take(14).forEach { l ->
                            Row { stops.forEachIndexed { i, (s, name) ->
                                Box(Modifier.width(if (i == 3) 330.dp else if (i == 1) 255.dp else 180.dp)) { CategorySign(l, s, name, listOf(412, 35, 7, 128)[i], pale, maxWidth = if (i == 3) 190.dp else 420.dp,
                                    modifier = Modifier.onGloballyPositioned { widths["$l$i"] = it.size.width / 2f }) }
                            } }
                        }
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(700); Thread.sleep(150); compose.mainClock.advanceTimeBy(700)
        val out = File("build/sign956").apply { mkdirs() }
        File(out, if (pale) "pale.png" else "dark.png").outputStream().use { hardwareShot(view!!.rootView).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(widths.isNotEmpty())
        // The room it was given is kept (beside the clock), a long name slides in it.
        widths.filterKeys { it.endsWith("3") }.forEach { (k, w) -> assertTrue("$k: $w", w <= 190.5f) }
    }

    @Test fun onArt() = sheet(false)
    @Test fun onPale() = sheet(true)

    @Test fun whatYouPickedStays() {
        assertTrue(signIsOwn(Features.PartBacking.LAYOUT, false, NameBackdrop.NONE))
        Features.PartBacking.values().filter { it != Features.PartBacking.LAYOUT }.forEach { assertFalse("$it", signIsOwn(it, false, NameBackdrop.NONE)) }
        assertFalse(signIsOwn(Features.PartBacking.LAYOUT, true, NameBackdrop.NONE))
        NameBackdrop.values().filter { it != NameBackdrop.NONE }.forEach { assertFalse("$it", signIsOwn(Features.PartBacking.LAYOUT, false, it)) }
        assertEquals(BarBacking.CAPSULE, StatusLook(BarBacking.TOOLBAR).asSign().backing)
    }
}
