package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 837 (D622): errors in plain words, never "null" or the system's own text. */
class PlainErrors837Test {
    @Test fun systemErrorsInPlainWords() {
        assertEquals("the server can't be found - check the connection", java.net.UnknownHostException("Unable to resolve host \"www.googleapis.com\": No address associated with hostname").plain())
        assertEquals("the storage is full", java.io.IOException("write failed: ENOSPC (No space left on device)").plain())
        assertEquals("Android doesn't allow Voltcap to open it", java.io.FileNotFoundException("/sdcard/a.zip: open failed: EACCES (Permission denied)").plain())
        assertEquals("the file isn't there any more", java.io.FileNotFoundException("/sdcard/a.zip (No such file or directory)").plain())
        assertEquals("the connection was lost", java.net.SocketException("Connection reset").plain())
        // wrapped, as coroutines and Retrofit do
        assertEquals("the server can't be found - check the connection", RuntimeException(java.net.UnknownHostException("x")).plain())
    }
    @Test fun ownWordsStay() {
        assertEquals("Couldn't apply the backup, so nothing was changed. (x)", IllegalStateException("Couldn't apply the backup, so nothing was changed. (x)", java.net.UnknownHostException("a")).plain())
        assertEquals("not a Voltcap backup", IllegalArgumentException("not a Voltcap backup").plain())
        assertEquals("Not a Voltcap backup.", IllegalArgumentException("not a Voltcap backup").plainSentence())
        assertEquals("Try again.", IllegalArgumentException("Try again.").plainSentence())
    }
    @Test fun neverNullOrTechnical() {
        for (t in listOf(NullPointerException(), IllegalStateException(), java.io.IOException("a.b.C@1f3a9c"), IllegalStateException("Attempt to invoke virtual method 'int java.lang.String.length()' on a null object reference"),
            RuntimeException("No Activity found to handle Intent { act=android.intent.action.VIEW }"))) {
            val p = t.plain()
            assertTrue(p, "null" !in p && "Intent" !in p && "java." !in p && p.startsWith("something unexpected"))
        }
    }

    /** No message on a screen is built from an exception's raw text again. (A pack author's shader / JSON notes, test hooks and logs aside.) */
    @Test fun noRawMessagesOnScreen() {
        val raw = Regex("""(Couldn't|Could not|failed|stopped)[^"]*\$\{(it|e|t)\.message""")
        val bad = java.io.File("src/main/java/com/shelf/launcher").walkTopDown().filter { it.extension == "kt" && it.name != "TestHooks.kt" && !it.name.startsWith("Qa") }.flatMap { f ->
            f.readLines().mapIndexedNotNull { i, l -> if (raw.containsMatchIn(l) && "Log." !in l && "TestLog" !in l) "${f.name}:${i + 1} ${l.trim().take(120)}" else null } }.toList()
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
