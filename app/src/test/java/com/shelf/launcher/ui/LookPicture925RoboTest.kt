package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.dp
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 925 (D989): a picture that can't be read, in the category looks: it left an empty place. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h360dp-land-hdpi")
internal class LookPicture925RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val ctx get() = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
    @After fun putBack() { coil.Coil.reset() }

    /** Every picture is a dead address. */
    private fun loader() = coil.Coil.setImageLoader(coil.ImageLoader.Builder(ctx).components {
        add(coil.intercept.Interceptor { chain -> coil.request.ErrorResult(null, chain.request, java.io.IOException("gone")) })
    }.build())

    @Test fun aPictureThatCannotBeReadGivesWayToTheSymbol() {
        loader()
        compose.setContent { LookPicture(CategoryTile("FAVORITES", "Favorites", null, emptyList(), 3, customImage = "file:///dead.png"), Modifier.size(200.dp, 100.dp)) }
        val end = System.nanoTime() + 10_000_000_000L
        fun width() = compose.onNodeWithContentDescription("Favorites").fetchSemanticsNode().size.width
        while (width() > 150 && System.nanoTime() < end) { Thread.sleep(20); shadowOf(Looper.getMainLooper()).idle(); compose.waitForIdle() }
        assertTrue("still the empty picture, ${width()} px wide", width() in 20..150)
    }
}
