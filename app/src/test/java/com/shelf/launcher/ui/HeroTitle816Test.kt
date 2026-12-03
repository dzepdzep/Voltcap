package com.shelf.launcher.ui

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 816 (D503, RP Classic Hero tiles on 71b94e4, settled: 'QA Case PS3' showed only "PlayStation 3 · Never played" - its logo address
 * failed and the hero drew an empty logo instead of the name). A logo that fails gives way to the name.
 */
class HeroTitle816Test {
    // (line endings normalised: D502)
    private val src = (File("src/main/java/com/shelf/launcher/ui/StyleHeroTiles.kt").takeIf { it.exists() }
        ?: File("app/src/main/java/com/shelf/launcher/ui/StyleHeroTiles.kt")).readText().replace("\r\n", "\n")

    @Test fun aFailedLogoFallsBackToTheName() {
        val body = src.substringAfter("private fun HeroTitle(").substringBefore("\n}\n")
        assertTrue("the logo is drawn only while it hasn't failed", body.contains("if (logo != null && !logoFailed) AsyncImage("))
        assertTrue("a failed logo is noted", body.contains("onError = { logoFailed = true }"))
        assertTrue("the flag resets for a new logo", body.contains("remember(logo)"))
        assertTrue("otherwise the name", body.contains(") else FitText(") && body.contains("titles.display(g.name)"))
    }
}
