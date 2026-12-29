package com.shelf.launcher.ui

import androidx.compose.ui.graphics.Color
import com.shelf.launcher.ui.theme.contrastRatio
import com.shelf.launcher.ui.theme.inkOnFill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 886: the writing on a filled key or tag always reads (3 : 1 at the least), and stays white where white reads. */
class InkOnFill886Test {
    @Test fun everyFillGetsWritingThatReads() {
        for (r in 0..255 step 17) for (g in 0..255 step 17) for (b in 0..255 step 17) {
            val c = Color(r, g, b)
            for (dark in listOf(Color(0xFF111111), Color(0xFF15171C), Color(0xFF24303B)))
                assertTrue("$r $g $b", contrastRatio(inkOnFill(c, dark), c) >= 3f)
        }
    }

    @Test fun whiteStaysOnDeepColoursAndGoesOnPaleOnes() {
        assertEquals(Color.White, inkOnFill(Color(0xFF2E75B0)))
        assertEquals(Color.White, inkOnFill(Color(0xFFB03A50)))
        for (pale in listOf(0xFFCBA9B2, 0xFFF08A24, 0xFF9DB0D0)) assertEquals(Color(0xFF111111), inkOnFill(Color(pale)))
    }

    /** No window keeps its own "white until it is very pale" rule beside the shared one. */
    @Test fun oneRule() {
        val dir = listOf("src/main/java/com/shelf/launcher/ui", "app/src/main/java/com/shelf/launcher/ui").map { java.io.File(it) }.first { it.exists() }
        val own = dir.listFiles()!!.filter { it.name.startsWith("Win") && it.extension == "kt" }
            .filter { Regex("""luminance\(\) > 0\.(4|5)\d*f\) (Color\(0x[0-9A-F]+\)|\w+) else Color\.White\b""").containsMatchIn(it.readText().replace("ShelfTheme.colors.let", "")) }
            .map { it.name }.filter { it != "WindowLook.kt" }
        assertEquals(emptyList<String>(), own)
    }
}
