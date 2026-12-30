package com.shelf.launcher.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 898: words on the second screen and on the small cards read in every theme. */
class Second898Test {
    @Test fun `new arrival's white words read on every colour`() {
        for (c in listOf(Color(0xFFE9A84A), Color(0xFFFFEB3B), Color.White, Color(0xFF2D72A9), Color(0xFF70F0C0), Color.Black))
            assertTrue("$c", contrast(Color.White, arrivalGround(c)) >= 5.4f)
    }

    @Test fun `the second screen draws no fixed white tint on the page itself`() {
        val dir = File("src/main/java/com/shelf/launcher/ui")
        // (what stays white there stands on art, on a pill or on a coloured plate)
        for (f in listOf("CompanionHub.kt", "SecondScreenHome.kt", "SecondGamesPage.kt")) File(dir, f).readLines().forEachIndexed { i, l ->
            assertTrue("$f:${i + 1} $l", !Regex("""background\((if \(selected\) ShelfTheme\.accent else )?Color\.White\.copy\(alpha""").containsMatchIn(l))
        }
    }
}
