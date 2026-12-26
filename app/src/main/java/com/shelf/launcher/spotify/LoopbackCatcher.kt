package com.shelf.launcher.spotify

import android.net.Uri
import android.util.Log
import java.net.InetAddress
import java.net.ServerSocket
import java.net.SocketTimeoutException

/**
 * Spotify only accepts https or loopback (http://127.0.0.1) redirect URIs for new apps, so the sign-in
 * comes back to a tiny one-shot web server inside Voltcap on 127.0.0.1 (never reachable from outside the
 * device). It answers exactly one request, hands the redirect to [onRedirect], shows a "back to Voltcap"
 * page, and closes. Gives up after [TIMEOUT_MS].
 */
internal class LoopbackCatcher(
    /** This sign-in's own `state`: only the redirect that carries it ends the wait (837, D664: an old tab loaded again did, and "connecting" never ended). */
    private val state: String,
    /** The app to come back to (the QA app has its own name). */
    private val packageName: String,
    private val onRedirect: (Uri) -> Unit,
    private val onTimeout: () -> Unit = {}
) {
    // A fixed port: Spotify's dashboard rejects a loopback address without one, so the exact
    // address (with this port) is what gets registered there.
    private val server = ServerSocket().apply {
        reuseAddress = true
        bind(java.net.InetSocketAddress(InetAddress.getByName("127.0.0.1"), PORT), 4)
        soTimeout = TIMEOUT_MS
    }
    val port: Int get() = server.localPort
    val redirectUri: String get() = "http://127.0.0.1:$port/callback"

    fun start() {
        Thread {
            try {
                // Browsers may first ask for /favicon.ico etc.: keep accepting until the callback arrives.
                while (!server.isClosed) {
                    val socket = server.accept()
                    // One silent or broken connection (a browser's spare pre-connect) must not end the sign-in:
                    // its own read timeout only drops that connection, and the loop takes the next one.
                    try { socket.use { s ->
                        s.soTimeout = 10_000
                        val line = s.getInputStream().bufferedReader().readLine().orEmpty() // "GET /callback?code=… HTTP/1.1"
                        val path = line.split(' ').getOrNull(1).orEmpty()
                        val isCallback = path.startsWith("/callback")
                        val uri = Uri.parse("http://127.0.0.1:$port$path")
                        val ours = isCallback && uri.getQueryParameter("state") == state
                        val body = if (isCallback) page(ours && uri.getQueryParameter("code") != null, packageName) else "Not found"
                        val out = s.getOutputStream()
                        out.write(
                            ("HTTP/1.1 ${if (isCallback) "200 OK" else "404 Not Found"}\r\n" +
                                "Content-Type: text/html; charset=utf-8\r\nConnection: close\r\n" +
                                "Content-Length: ${body.toByteArray().size}\r\n\r\n$body").toByteArray()
                        )
                        out.flush()
                        if (isCallback) {
                            onRedirect(uri)
                            if (ours) server.close()
                        }
                    } } catch (e: java.io.IOException) {
                        if (server.isClosed) throw e
                    }
                }
            } catch (_: SocketTimeoutException) {
                // Nobody came back within the time limit: the sign-in is over (not "connecting" forever).
                runCatching(onTimeout)
            } catch (e: Exception) {
                if (!server.isClosed) Log.w("LoopbackCatcher", "sign-in receiver failed", e)
            } finally {
                runCatching { server.close() }
            }
        }.apply { isDaemon = true; name = "spotify-signin" }.start()
    }

    fun close() = runCatching { server.close() }

    companion object {
        const val TIMEOUT_MS = 10 * 60_000
        const val PORT = 43821
        // Brings Voltcap back to the front (the voltcap:// link is handled by SpotifyAuthActivity).
        private fun back(packageName: String) = "intent://spotify-callback?done=1#Intent;scheme=voltcap;package=$packageName;end"

        /** [done]: Spotify said yes; else the page says the sign-in did not finish. */
        internal fun page(done: Boolean, packageName: String) = """
            <!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1">
            <title>Voltcap</title></head>
            <body style="background:#111;color:#eee;font-family:sans-serif;text-align:center;padding-top:20vh">
            <h2>${if (done) "Spotify said yes" else "Spotify isn't connected"}</h2><p>${if (done) "Voltcap finishes the sign-in now." else "Go back to Voltcap and choose Connect again."}</p>
            <p><a style="color:#ffd84a;font-size:1.3em" href="${back(packageName)}">Back to Voltcap</a></p>
            <script>setTimeout(function(){location.href="${back(packageName)}";},300);</script>
            </body></html>
        """.trimIndent()
    }
}
