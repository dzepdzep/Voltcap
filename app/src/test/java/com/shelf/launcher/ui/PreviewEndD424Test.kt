package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 795 (D424, S1 KONKR + S2 RP Classic 1 Dec: a second QA preview in the same process showed the saved layout (Classic) from its
 * first scale change on, and the 'extra' / 'd64' stills were of Classic). Each preview end is acted on once, and the test scale
 * never changes the launcher screen's composition tree (the rebuild re-ran the "preview ended" effect).
 */
internal class PreviewEndD424Test {
    @Test fun eachPreviewEndIsHandledOnce() {
        TestHooks.previewEndHandled = 0
        assertTrue(TestHooks.takePreviewEnd(1))
        assertFalse("the screen composed again later must not reload the layout", TestHooks.takePreviewEnd(1))
        assertTrue(TestHooks.takePreviewEnd(2))
        assertFalse(TestHooks.takePreviewEnd(2))
        assertEquals(2, TestHooks.previewEndHandled)
    }

    @Test fun testScaleKeepsOneTree() {
        val src = File("src/main/java/com/shelf/launcher/ui/TestHooks.kt").readText()
        val body = src.substringAfter("internal fun WithTestScale(").substringBefore("\n}\n")
        assertFalse("no branch that calls content() outside the provider", body.contains("if (s == null) content()"))
        assertTrue(body.contains("CompositionLocalProvider"))
        assertTrue(File("src/main/java/com/shelf/launcher/ui/LauncherScreen.kt").readText().contains("TestHooks.takePreviewEnd(previewEnds)"))
    }
}
