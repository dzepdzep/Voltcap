package com.shelf.launcher.ui

import android.graphics.RuntimeShader
import com.shelf.launcher.ui.theme.ThemeMotif
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 923: every animated background compiles with Android's own shader compiler. The browser preview takes things Android
 * refuses, and the app then quietly shows the plain fallback picture.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class ShaderCompile923RoboTest {
    // (the simulator's compiler is a little older than Android 13's: it reads a picture with sample(x, p), not x.eval(p))
    private fun error(source: String): String? =
        runCatching { RuntimeShader(source.replace(Regex("""(\w+)\.eval\("""), "sample($1, ")) }.exceptionOrNull()?.let { it.message ?: it.toString() }

    @Test fun everySceneCompiles() {
        val scenes = ThemeMotif.entries.filter { !it.custom && ThemeShaders.source(it).isNotBlank() }
        assertTrue("the scenes are there: ${scenes.size}", scenes.size > 150)
        val bad = scenes.mapNotNull { m -> error(ThemeShaders.source(m))?.let { "$m: ${it.take(300)}" } }
        assertEquals(emptyList<String>(), bad)
    }

    /** The check itself: this compiler does refuse a broken scene. */
    @Test fun aBrokenSceneIsRefused() {
        assertTrue(error("half4 main(float2 p) { return half4(nothing, 1.0); }") != null)
    }
}
