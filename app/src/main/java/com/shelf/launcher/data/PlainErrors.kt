package com.shelf.launcher.data

/**
 * 837 (D622): what went wrong, in words for a person. Messages said "Couldn't import: null", "Unable to resolve host "www.googleapis.com": No
 * address associated with hostname" or "No Activity found to handle Intent { act=… }". A message of Voltcap's own (thrown with words for the
 * screen) stays as it is; the system's are put plainly. Reads after "Couldn't save: " - small first letter, no full stop.
 */
internal fun Throwable.plain(): String =
    knownProblem(this)
        ?: message?.trim()?.takeIf { it.isNotEmpty() && !TECHNICAL.containsMatchIn(it) }
        ?: generateSequence(cause) { it.cause }.take(6).firstNotNullOfOrNull(::knownProblem)
        ?: "something unexpected went wrong (${javaClass.simpleName.ifBlank { "unknown" }})"

/** 837 (D644): [plain] for a key being tried out: a refusal is about the key, everything else about the connection or the server. */
internal fun keyProblem(t: Throwable): String =
    if (t is retrofit2.HttpException && t.code() in listOf(400, 401, 403)) "the key wasn't accepted - check it" else t.plain()

/** [plain] as a sentence of its own. */
internal fun Throwable.plainSentence(): String = plain().replaceFirstChar { it.uppercase() }.let { if (it.last() in ".!?") it else "$it." }

private val TECHNICAL = Regex("""Exception|Error:|Errno|\bE[A-Z]{4,}\b|Intent \{|Intent\.|exposed beyond|\b(java|javax|kotlin|android|com|okhttp3)\.[a-z]|@[0-9a-f]{5,}|null object|(?i)unable to resolve host""")

private fun knownProblem(t: Throwable): String? {
    val m = t.message.orEmpty()
    return when {
        "ENOSPC" in m || "No space left" in m -> "the storage is full"
        "EROFS" in m || "Read-only file system" in m -> "that storage can only be read, not written to"
        t is SecurityException || "EACCES" in m || "EPERM" in m || "Permission denied" in m || "Permission Denial" in m -> "Android doesn't allow Voltcap to open it"
        t is java.net.UnknownHostException -> "the server can't be found - check the connection"
        t is java.net.SocketTimeoutException || t is kotlinx.coroutines.TimeoutCancellationException -> "it took too long to answer"
        t is java.net.ConnectException || t is java.net.NoRouteToHostException -> "the server can't be reached"
        t is java.net.SocketException -> "the connection was lost"
        t is javax.net.ssl.SSLException -> "the secure connection failed - check the date and time"
        t is android.content.ActivityNotFoundException -> "the app, or the screen Voltcap opens in it, isn't there"
        t is java.io.FileNotFoundException || t is java.nio.file.NoSuchFileException -> "the file isn't there any more"
        t is java.util.zip.ZipException -> "the file is damaged"
        t is java.io.EOFException -> "the data ended too early"
        t is com.google.gson.JsonParseException || t is org.json.JSONException || t is com.google.gson.stream.MalformedJsonException -> "the data isn't in the right format"
        t is OutOfMemoryError -> "there isn't enough free memory"
        t is retrofit2.HttpException -> when (t.code()) {
            401, 403 -> "the sign-in wasn't accepted (${t.code()})"
            404 -> "it wasn't found (404)"
            429 -> "too many requests just now - try again later"
            in 500..599 -> "the server has a problem just now (${t.code()})"
            else -> "the server answered with an error (${t.code()})"
        }
        else -> null
    }
}
