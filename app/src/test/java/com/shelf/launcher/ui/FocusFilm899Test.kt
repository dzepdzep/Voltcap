package com.shelf.launcher.ui

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 899: what you stand on is never darker than the things beside it (Material's film was black, over names and pictures too). */
class FocusFilm899Test {
    @Test fun theFilmIsTheThemesInk() {
        val s = listOf("src/main/java/com/shelf/launcher/ui/theme/Theme.kt", "app/src/main/java/com/shelf/launcher/ui/theme/Theme.kt").map(::File).first { it.exists() }.readText()
        assertTrue(s.contains("FocusFilm(colors.textPrimary) { PlainTextLines(content) }"))
        assertTrue(com.shelf.launcher.ui.theme.FOCUS_FILM.focusedAlpha <= 0.05f)
    }
}
