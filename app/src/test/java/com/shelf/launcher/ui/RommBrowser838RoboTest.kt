package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Romm
import com.shelf.launcher.data.RommCredentials
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.net.InetSocketAddress

/**
 * 838: the RomM browser against a server of its own - 60 consoles leave room for the games (D673), a game that comes twice
 * doesn't end Voltcap (D674), a server without totals is read to its end (D675).
 *   VOLTCAP_DIALOGS set -> its picture in app/build/dialogs837/romm838. CLOUD RENDER - never hardware evidence.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-hdpi")
class RommBrowser838RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: org.junit.rules.RuleChain = org.junit.rules.RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private lateinit var server: HttpServer
    private val creds get() = RommCredentials("http://127.0.0.1:${server.address.port}", "t", "", "")
    /** The server's games of one console: 130, and one of the first page again on the second. */
    private val total = 130
    @Volatile private var withTotal = true

    private fun rom(i: Int) = """{"id":$i,"platform_id":1,"name":"${if (i == 2) "The Legend of the Very Long Name: Chronicles of the Forgotten Kingdom" else "Game number $i"}","fs_name":"g$i.zip","fs_size_bytes":${i * 900_000L},"path_cover_small":null}"""

    @Before fun serve() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        fun on(path: String, body: (Map<String, String>) -> String) = server.createContext(path) { x ->
            val q = x.requestURI.query.orEmpty().split('&').filter { '=' in it }.associate { it.substringBefore('=') to it.substringAfter('=') }
            val b = body(q).toByteArray(); x.sendResponseHeaders(200, b.size.toLong()); x.responseBody.use { it.write(b) }
        }
        val names = listOf("psx" to "PlayStation", "snes" to "Super Nintendo Entertainment System", "gba" to "Game Boy Advance", "n64" to "Nintendo 64")
        on("/api/platforms") { (1..60).joinToString(",", "[", "]") { i -> val (s, n) = names[(i - 1) % 4]
            """{"id":$i,"slug":"$s","fs_slug":"$s","display_name":"${if (i <= 4) n else "$n $i"}","rom_count":${200 - i}}""" } }
        on("/api/roms") { q ->
            val o = q["offset"]!!.toInt(); val n = q["limit"]!!.toInt()
            val page = (o until minOf(total, o + n)).map { rom(if (it == 60) 5 else it + 1) }
            if (withTotal) """{"items":[${page.joinToString(",")}],"total":$total}""" else page.joinToString(",", "[", "]")
        }
        server.start()
    }

    @After fun stop() = server.stop(0)

    @Test fun aServerWithoutTotalsIsReadToItsEnd() = runBlocking {
        withTotal = false
        val seen = ArrayList<Int>(); var all: Int
        do { val p = Romm.roms(creds, 1, "", seen.size); seen += p.items.map { it.id }; all = p.total } while (seen.size < all && p.items.isNotEmpty())
        assertEquals(total, seen.size)
        withTotal = true
        assertEquals(total, Romm.roms(creds, 1, "", 0).total)
    }

    @Test fun sixtyConsolesLeaveRoomForTheGamesAndOneThatComesTwiceIsNoCrash() {
        compose.mainClock.autoAdvance = false
        lateinit var root: android.view.View
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            root = androidx.compose.ui.platform.LocalView.current
            Box(Modifier.fillMaxSize()) { RommBrowser({}, {}, creds) }
        } }
        fun frames(until: () -> Boolean): Boolean {
            repeat(400) {
                compose.mainClock.advanceTimeBy(50)
                org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50))
                if (until()) return true
                Thread.sleep(10)
            }
            return false
        }
        fun shown(t: String) = compose.onAllNodesWithText(t).fetchSemanticsNodes().isNotEmpty()
        assertTrue("no games", frames { shown("Game number 1") })
        frames { false }.let { }
        if (System.getenv("VOLTCAP_DIALOGS") != null) {
            val v = org.robolectric.shadows.ShadowDialog.getLatestDialog()?.window?.decorView ?: root.rootView
            val f = java.io.File("build/dialogs837/romm838").apply { mkdirs() }.resolve("RommBrowser.png")
            java.io.FileOutputStream(f).use { hardwareShot(v).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
        val top = compose.onNodeWithText("Game number 1").getUnclippedBoundsInRoot().top
        assertTrue("the games start at $top of 480", top < 330.dp)
        // Down to the second page, where game 5 comes again.
        compose.onNode(androidx.compose.ui.test.hasScrollToIndexAction()).let { grid ->
            grid.fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsActions.ScrollToIndex].action!!.invoke(55)
        }
        assertTrue("the second page never came", frames {
            runCatching { compose.onNode(androidx.compose.ui.test.hasScrollToIndexAction()).fetchSemanticsNode()
                .config[androidx.compose.ui.semantics.SemanticsActions.ScrollToIndex].action!!.invoke(100) }.isSuccess && shown("Game number 102")
        })
    }
}
