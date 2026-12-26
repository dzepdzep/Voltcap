package com.shelf.launcher.data.guide

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Update 838 (D684): a wiki guide in reading order, and one with a page missing isn't kept as if it were whole. */
@RunWith(RobolectricTestRunner::class)
class WikiPages838Test {
    private fun answer(text: String) = """{"parse":{"text":{"*":"<p>$text</p>"}}}"""

    @Test fun worldTwoComesBeforeWorldTen() {
        val json = listOf("G/World 1", "G/World 10", "G/World 11", "G/World 2", "G/Controls").joinToString(",", """{"query":{"allpages":[""", "]}}") { """{"title":"$it"}""" }
        assertEquals(listOf("G/Controls", "G/World 1", "G/World 2", "G/World 10", "G/World 11"), WikiPages.titles(json))
        assertEquals(emptyList<String>(), WikiPages.titles(null))
        // An order that sorting can rely on, whatever the names are.
        val odd = listOf("", "2", "a", "02", "a2", "A2b", "10a", "World", "World 3", "World 3 b")
        for (a in odd) for (b in odd) assertEquals("$a / $b", Integer.signum(WikiPages.READING.compare(a, b)), -Integer.signum(WikiPages.READING.compare(b, a)))
    }

    @Test fun aPageThatDidNotComeLeavesTheGuideOld(): Unit = runBlocking {
        val pages = listOf("G", "G/World 1", "G/World 2")
        val (md, whole) = WikiPages.markdown("G", pages) { answer("Text of $it") }
        assertTrue(whole)
        assertEquals(listOf("G", "World 1", "World 2"), GuideParser.parseMarkdown(md, "G").map { it.title })
        val (part, all) = WikiPages.markdown("G", pages) { if (it.endsWith("1")) null else answer("Text of $it") }
        assertFalse(all)
        assertEquals(listOf("G", "World 2"), GuideParser.parseMarkdown(part, "G").map { it.title })
        assertEquals(0L, WikiPages.fetchedAt(all))
        // A page the wiki has no text for is no reason to fetch everything again.
        assertTrue(WikiPages.markdown("G", pages) { if (it.endsWith("1")) """{"error":{"code":"missingtitle"}}""" else answer("x") }.second)
    }
}
