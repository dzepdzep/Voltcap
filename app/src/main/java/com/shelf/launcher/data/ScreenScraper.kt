package com.shelf.launcher.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.JsonObject
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.QueryMap
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * ScreenScraper (screenscraper.fr) — the database emulation frontends use.
 * Finds ROMs by filename, size and checksum rather than a title search, and
 * has box art, 3D boxes, screenshots, fan art and logos for retro systems.
 *
 * Every request needs a developer ID/password (requested once from
 * ScreenScraper's forum, per app) and, optionally, the person's own free
 * ScreenScraper account, which raises their daily quota.
 *
 * Only for ROMs: ScreenScraper doesn't cover Android apps.
 */
data class ScreenScraperCredentials(
    val devId: String,
    val devPassword: String,
    val username: String?,
    val password: String?
)

/**
 * Update 516 (owner: "a regular user doesn't have a developer ID — it should only ask for their user and password"): every
 * ScreenScraper request needs a developer ID / password per APP. Batch 517 (security): 0.6.68 built Voltcap's own into the
 * APK, where anyone could read it; now it stays on Voltcap's service ([VoltcapService]), which adds it to each request. The
 * dialog still asks only for the person's account. Builds without the service (a fork) keep the developer fields.
 */
object ScreenScraperDevKey {
    /** Voltcap's service as the "developer key" (a marker, never a real key), or null when this build has no service. */
    val builtIn: Pair<String, String>? get() = if (VoltcapService.configured) VoltcapService.SERVICE_ID to VoltcapService.SERVICE_ID else null

    /** The software name sent with every request (ScreenScraper's "softname"; the name the key was requested for). */
    val softName: String get() = com.shelf.launcher.BuildConfig.SS_SOFT_NAME.trim().ifEmpty { "ShelfLauncher" }

    internal fun of(id: String?, password: String?): Pair<String, String>? {
        val i = id?.trim().orEmpty(); val p = password?.trim().orEmpty()
        return if (i.isEmpty() || p.isEmpty()) null else i to p
    }

    /** A saved developer key wins (someone who entered their own keeps it); a blank one means the built-in key. */
    internal fun resolve(savedId: String?, savedPassword: String?, builtIn: Pair<String, String>?): Pair<String, String>? =
        of(savedId, savedPassword) ?: builtIn
}

class ScreenScraperStore(context: Context) {
    private val app = context.applicationContext
    private val prefs: SharedPreferences by lazy { SecureStore.open(app, ENCRYPTED, "ScreenScraper", listOf(FALLBACK)).prefs } // (848, D24)

    fun load(): ScreenScraperCredentials? {
        // (Connected = something was saved. Update 516: a blank developer key there means the one built into the app.)
        val savedId = prefs.getString(KEY_DEV_ID, null) ?: return null
        val key = ScreenScraperDevKey.resolve(savedId, prefs.getString(KEY_DEV_PASSWORD, null), ScreenScraperDevKey.builtIn) ?: return null
        return ScreenScraperCredentials(
            key.first, key.second,
            prefs.getString(KEY_USER, null),
            prefs.getString(KEY_PASSWORD, null)
        )
    }

    fun save(c: ScreenScraperCredentials) {
        prefs.edit()
            .putString(KEY_DEV_ID, c.devId)
            .putString(KEY_DEV_PASSWORD, c.devPassword)
            .putString(KEY_USER, c.username)
            .putString(KEY_PASSWORD, c.password)
            .apply()
        SecureStore.clearRelogin(app, "ScreenScraper")
        SsMedia.signInChanged()
    }

    fun clear() { prefs.edit().clear().apply(); SsMedia.signInChanged() }


    companion object {
        private const val ENCRYPTED = "screenscraper_credentials_encrypted"
        private const val FALLBACK = "screenscraper_credentials"
        private const val KEY_DEV_ID = "dev_id"
        private const val KEY_DEV_PASSWORD = "dev_password"
        private const val KEY_USER = "username"
        private const val KEY_PASSWORD = "password"
    }
}

interface ScreenScraperApi {
    // Raw bodies: on errors ScreenScraper answers with plain text (sometimes
    // French) instead of JSON, so parsing is done by hand.
    @GET("jeuInfos.php")
    suspend fun gameInfo(@QueryMap params: Map<String, String>): Response<ResponseBody>

    @GET("ssuserInfos.php")
    suspend fun userInfo(@QueryMap params: Map<String, String>): Response<ResponseBody>

    @GET("ssinfraInfos.php")
    suspend fun infraInfo(@QueryMap params: Map<String, String>): Response<ResponseBody>

    /** Update 338: games found by name (up to 30, likeliest first), for a ROM its file didn't find. */
    @GET("jeuRecherche.php")
    suspend fun searchGames(@QueryMap params: Map<String, String>): Response<ResponseBody>

    /** Every system with its maker, start date and artwork (logo, photo, fan art, video). */
    @GET("systemesListe.php")
    suspend fun systemList(@QueryMap params: Map<String, String>): Response<ResponseBody>
}

/**
 * Batch 517: requests made with Voltcap's service marker go to the service (which adds the developer key); the person's
 * account travels in headers there, never in an address. Requests with a developer key someone entered go straight to
 * ScreenScraper as before.
 */
private class RoutingScreenScraperApi(private val direct: ScreenScraperApi, private val service: ScreenScraperApi?) : ScreenScraperApi {
    private fun pick(p: Map<String, String>): ScreenScraperApi =
        if (p["devid"] == VoltcapService.SERVICE_ID) service ?: throw java.io.IOException("Voltcap's service isn't available in this build.") else direct
    override suspend fun gameInfo(params: Map<String, String>) = pick(params).gameInfo(params)
    override suspend fun userInfo(params: Map<String, String>) = pick(params).userInfo(params)
    override suspend fun infraInfo(params: Map<String, String>) = pick(params).infraInfo(params)
    override suspend fun searchGames(params: Map<String, String>) = pick(params).searchGames(params)
    override suspend fun systemList(params: Map<String, String>) = pick(params).systemList(params)
}

/** The service's request: the markers and output removed, the account moved into headers, the install id added. */
private val serviceCredentialsInterceptor = okhttp3.Interceptor { chain ->
    val req = chain.request()
    val u = req.url
    val b = req.newBuilder()
    u.queryParameter("ssid")?.takeIf { it.isNotEmpty() }?.let { b.header("X-SS-User", it) }
    u.queryParameter("sspassword")?.takeIf { it.isNotEmpty() }?.let { b.header("X-SS-Password", it) }
    val clean = u.newBuilder().apply { listOf("devid", "devpassword", "softname", "ssid", "sspassword", "output").forEach { removeAllQueryParameters(it) } }.build()
    chain.proceed(b.url(clean).build())
}

private fun screenScraperClient(service: Boolean): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(20, TimeUnit.SECONDS)
    // Batch 519: ScreenScraper sometimes needs ~45 s before it answers; the service waits up to 60 s, so the app a bit longer.
    .readTimeout(if (service) 75L else 45L, TimeUnit.SECONDS)
    .callTimeout(90, TimeUnit.SECONDS)
    .apply { if (service) { addInterceptor(serviceCredentialsInterceptor); addInterceptor(VoltcapService.interceptor) } }
    .build()

fun createScreenScraperApi(): ScreenScraperApi {
    val service = VoltcapService.retrofitBase?.let { base ->
        Retrofit.Builder().baseUrl(base.resolve("v1/ss/")!!).client(screenScraperClient(true)).build()
            .create(ScreenScraperApi::class.java)
    }
    return RoutingScreenScraperApi(createDirectScreenScraperApi(), service)
}

private fun createDirectScreenScraperApi(): ScreenScraperApi {
    // ScreenScraper is often slow under load; the default 10s gives up too early.
    val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        // Update 182: never longer than this per request (a server trickling bytes kept a lookup open for good).
        .callTimeout(90, TimeUnit.SECONDS)
        .build()
    return Retrofit.Builder()
        .baseUrl("https://api.screenscraper.fr/api2/")
        .client(client)
        .build()
        .create(ScreenScraperApi::class.java)
}

class ScreenScraperRepository(private val api: ScreenScraperApi) {

    // Free accounts get one request "thread" — requests go strictly one at a
    // time, with a short gap, so the scraper never trips the limit.
    // Update 175: accounts allowed more threads (ScreenScraper says how many in every answer, "maxthreads") get that
    // many requests at once (up to 4), with the gap shared between them — scraping a big library goes that much faster.
    private val gate = Mutex()
    @Volatile private var slots = kotlinx.coroutines.sync.Semaphore(1)
    @Volatile private var threads = 1
    /** Update 207: requests at once the account may make (1 until an answer has said; Save all's ScreenScraper lanes). */
    val allowedThreads: Int get() = threads
    private val gson = Gson()
    private var lastRequestAt = 0L

    private suspend fun <T> throttled(block: suspend () -> T): T {
        val s = slots
        s.acquire()
        try {
            gate.withLock {
                val gap = (MIN_GAP_MS / threads).coerceAtLeast(400L)
                val wait = gap - (System.currentTimeMillis() - lastRequestAt)
                if (wait > 0) delay(wait)
                lastRequestAt = System.currentTimeMillis()
            }
            return block()
        } finally {
            // One thread: the gap counts from the end of the last answer (as before).
            if (threads == 1) synchronized(this) { lastRequestAt = System.currentTimeMillis() }
            s.release()
        }
    }

    /** Update 175: the number of requests at once the account may make, read from an answer's "ssuser". */
    private fun learnThreads(root: JsonObject?) {
        val n = root?.obj("response")?.obj("ssuser")?.str("maxthreads")?.toIntOrNull() ?: return
        val want = n.coerceIn(1, 4)
        if (want != threads) {
            threads = want
            slots = kotlinx.coroutines.sync.Semaphore(want)
        }
    }

    private fun baseParams(c: ScreenScraperCredentials): MutableMap<String, String> = mutableMapOf(
        "devid" to c.devId,
        "devpassword" to c.devPassword,
        "softname" to ScreenScraperDevKey.softName,
        "output" to "json"
    ).apply {
        if (!c.username.isNullOrBlank() && !c.password.isNullOrBlank()) {
            put("ssid", c.username)
            put("sspassword", c.password)
        }
    }

    /** Null when the credentials work, otherwise a message to show. */
    suspend fun testConnection(c: ScreenScraperCredentials): String? = try {
        val response = throttled {
            if (c.username.isNullOrBlank()) api.infraInfo(baseParams(c)) else api.userInfo(baseParams(c))
        }
        val body = response.body()?.string() ?: response.errorBody()?.string().orEmpty()
        when {
            response.isSuccessful && parseJson(body) != null -> null
            else -> explainError(response.code(), body)
        }
    } catch (e: Exception) {
        "Couldn't reach ScreenScraper: ${e.plain()}"
    }

    // Recent lookups, so fetching art and details for the same game costs one
    // request, not two. Small on purpose — it only needs to bridge the two calls.
    private val recent = object : LinkedHashMap<String, JsonObject?>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, JsonObject?>?) = size > 48
    }

    /** ScreenScraper's record ("jeu") for one ROM, or null if unknown / not a ROM. */
    /**
     * Update 205: how each game's last look-up went (its key → a short reason), for Settings › Metadata › Scraping's real
     * media report: found, not on ScreenScraper, no sure match, no connection, or what the server answered (429: too many
     * requests at once; 401 / 403 / 430: the login or the day's quota).
     */
    val lookupOutcome = java.util.concurrent.ConcurrentHashMap<String, String>()

    /** (Update 238, #111) The checksum each lookup sent ([isHacksOwn]). */
    private val sentMd5 = java.util.concurrent.ConcurrentHashMap<String, String>()

    /**
     * (Update 238, #111) Whether ScreenScraper's [jeu] really is ROM hack [game]'s own entry (ScreenScraper lists many
     * hacks as games of their own): the rom it answered with has the file's own checksum, or — for a hack whose title
     * names it — one of its names is that title. Otherwise (a checksum it doesn't know, matched by file name) it is the
     * base game's, whose box, logo, scans and clips aren't the hack's: the hack keeps the placeholder / other art.
     * Anything that isn't a fan hack is unaffected.
     */
    private fun isHacksOwn(jeu: JsonObject, game: Game): Boolean {
        val hack = RomHacks.fanHack(game) ?: return true
        val ours = sentMd5[game.stableKey]
        if (ours != null) {
            val roms = listOfNotNull(jeu.obj("rom")) + jeu.arr("roms")?.mapNotNull { it as? JsonObject }.orEmpty()
            if (roms.any { it.str("rommd5")?.equals(ours, ignoreCase = true) == true }) return true
        }
        val names = jeu.arr("noms")?.mapNotNull { (it as? JsonObject)?.str("text") }.orEmpty()
        return RomHacks.namesTheHack(hack, names)
    }

    private suspend fun lookup(c: ScreenScraperCredentials, game: Game): JsonObject? {
        if (game.sourceType != SourceType.ROM) return null
        synchronized(recent) { if (recent.containsKey(game.stableKey)) return recent[game.stableKey] }
        // File checks (and an .m3u read) off the main thread: callers may be on it (update 91).
        val (file, length) = withContext(Dispatchers.IO) { romFileFor(game)?.let { it to it.length() } } ?: return null

        val params = baseParams(c).apply {
            put("romtype", "rom")
            put("romnom", file.name)
            put("romtaille", length.toString())
            systemId(game)?.let { put("systemeid", it.toString()) }
            // A checksum makes the match exact. Skipped for big disc images,
            // where reading gigabytes per game would make scraping crawl —
            // name + size already identify those well.
            if (length <= MAX_HASH_BYTES) {
                md5Of(file)?.let { put("md5", it); sentMd5[game.stableKey] = it }
            }
        }

        val response = try {
            throttled { api.gameInfo(params) }
        } catch (e: Exception) {
            lookupOutcome[game.stableKey] = OUTCOME_OFFLINE
            return null // network trouble: don't remember, so a retry can work
        }
        var jeu = if (response.isSuccessful) {
            parseJson(response.body()?.string().orEmpty())?.also { learnThreads(it) }?.obj("response")?.obj("jeu")
        } else {
            runCatching { response.errorBody()?.close() } // an unread error body keeps its connection busy
            null
        }
        // Update 338 (Toni: games with Voltcap's own case instead of their real one — Asterix (Rev 1) on PS1, most of
        // the 3DS games): the file wasn't known (a big disc / card image is sent without its checksum, and its file name
        // seldom matches), so the game is looked for by its name — on its own console only.
        if (jeu == null && (response.isSuccessful || response.code() == 404)) {
            jeu = runCatching { searchByName(c, game) }.getOrNull()
        }
        lookupOutcome[game.stableKey] = when {
            jeu != null -> OUTCOME_FOUND
            response.isSuccessful || response.code() == 404 -> OUTCOME_UNKNOWN
            else -> "ScreenScraper answered ${response.code()}"
        }
        // Only a clear "not found" is remembered; server trouble isn't.
        if (response.isSuccessful || response.code() == 404) {
            synchronized(recent) { recent[game.stableKey] = jeu }
        }
        // Update 202: the game's manual noted from this same answer (whatever it was asked for) — no request of its own.
        // Downloaded only when it's opened (ManualLinks).
        if (jeu != null || response.code() == 404) runCatching {
            ManualLinks.note(game.stableKey, jeu?.takeIf { isConfidentMatch(it, game) }?.let { manualFrom(it, game) })
        }
        return jeu
    }

    /** Update 202: the manual's address in [jeu] (ScreenScraper's "manuel" media), its best region for [game]; null: none. */
    /** Update 338: [s] without accents (Pokémon → Pokemon), so names match however they're written. */
    private fun plain(s: String): String =
        java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

    /** Update 338: a name's words for matching by name — single letters and numbers count (Pokémon X / Y, Advance Wars 2). */
    private fun tokens(name: String): List<String> =
        plain(name).replace(Regex("[(\\[][^)\\]]*[)\\]]"), " ").lowercase().split(Regex("[^a-z0-9]+"))
            .filter { it.isNotEmpty() && it !in setOf("the", "of", "and", "disc", "a") }

    /**
     * Update 338: [game] looked for by its name on ScreenScraper (jeuRecherche), on its own console only, and only taken
     * when the name matches well (most of its words). Marked, so [isConfidentMatch] checks the name whatever the file's size.
     */
    private suspend fun searchByName(c: ScreenScraperCredentials, game: Game): JsonObject? {
        val system = systemId(game) ?: return null
        val title = game.name.replace(Regex("[(\\[][^)\\]]*[)\\]]"), " ").replace(Regex("\\s+"), " ").trim()
        if (title.length < 2) return null
        val params = baseParams(c).apply { put("systemeid", system.toString()); put("recherche", title) }
        val r = throttled { api.searchGames(params) }
        if (!r.isSuccessful) { runCatching { r.errorBody()?.close() }; return null }
        val jeux = parseJson(r.body()?.string().orEmpty())?.obj("response")?.arr("jeux")?.mapNotNull { it as? JsonObject }.orEmpty()
        val ours = tokens(game.name)
        if (ours.isEmpty()) return null
        fun score(j: JsonObject): Int {
            if (j.obj("systeme")?.str("id")?.toIntOrNull() != system) return -1
            val names = j.arr("noms")?.mapNotNull { (it as? JsonObject)?.str("text") }.orEmpty()
            return names.maxOfOrNull { n ->
                val w = tokens(n)
                // Numbers and single letters tell games apart (Pokémon X / Y, a sequel): they must all be there.
                if (ours.any { (it.length == 1 || it.all(Char::isDigit)) && it !in w }) return@maxOfOrNull -1
                // A word of ours missing (Pokémon X for Pokémon Y) never wins over the exact name.
                if (w == ours) 100 else ours.count { it in w } * 10 - (w.size - ours.size).coerceAtLeast(0) - ours.count { it !in w } * 3
            } ?: -1
        }
        val need = ((ours.size + 1) / 2) * 10 - 5
        val best = jeux.map { it to score(it) }.filter { it.second >= need }.maxByOrNull { it.second }?.first ?: return null
        // The list's entries can come without their media: the game's full record by its id then.
        val full = if (best.arr("medias") != null) best else best.str("id")?.let { id ->
            val p2 = baseParams(c).apply { put("gameid", id); put("systemeid", system.toString()) }
            val r2 = throttled { api.gameInfo(p2) }
            if (r2.isSuccessful) parseJson(r2.body()?.string().orEmpty())?.obj("response")?.obj("jeu")
            else { runCatching { r2.errorBody()?.close() }; null }
        } ?: return null
        full.addProperty(BY_NAME, true)
        lookupOutcome[game.stableKey] = OUTCOME_FOUND
        return full
    }

    private fun manualFrom(jeu: JsonObject, game: Game): String? {
        val manuals = jeu.arr("medias")?.mapNotNull { it as? JsonObject }
            ?.filter { it.str("type") == "manuel" && !it.str("url").isNullOrBlank() }
            .orEmpty()
        if (manuals.isEmpty()) return null
        val order = ManualLinks.regionOrder(game)
        val best = manuals.minByOrNull { m ->
            val r = m.str("region")?.lowercase()
            order.indexOf(r).let { if (it >= 0) it else 100 + regionRank(r) }
        }
        return best?.str("url")?.let { SsMedia.clean(it) }
    }

    /**
     * Update 202: a ScreenScraper media address ([url], kept without the login) ready to download: this app's developer
     * ID and your account (ssid / sspassword — your quota, and media only members get) put in, as every API request has.
     */
    fun withLogin(url: String, c: ScreenScraperCredentials?): String =
        url.toHttpUrlOrNull()?.let { SsMedia.resolve(it, c).toString() } ?: url

    /** Art for one ROM, or null if ScreenScraper doesn't know it (or it's not a ROM). */
    suspend fun fetchArt(c: ScreenScraperCredentials, game: Game): GameArt? {
        // (Update 231, #39: the cover too never from another console's game — it's the case front's and the label's fallback.)
        // (Update 238, #111: a ROM hack only from its own entry — isHacksOwn.)
        val jeu = lookup(c, game)?.takeIf { sameSystem(it, game) && isHacksOwn(it, game) } ?: return null
        val medias = jeu.arr("medias")?.mapNotNull { it as? JsonObject } ?: return null

        fun pick(vararg types: String, maxWidth: Int): String? {
            for (type in types) {
                val candidates = medias.filter { it.str("type") == type }
                if (candidates.isEmpty()) continue
                val best = candidates.minByOrNull { regionRank(it.str("region")) } ?: continue
                val url = best.str("url") ?: continue
                return if ("mediaJeu.php" in url && "maxwidth" !in url) "$url&maxwidth=$maxWidth" else url
            }
            return null
        }

        val art = GameArt(
            gridUrl = pick("box-2D", "box-3D", maxWidth = 600),
            wideGridUrl = pick("screenmarquee", "fanart", "ss", maxWidth = 920),
            heroUrl = pick("fanart", "ss", "sstitle", maxWidth = 1920),
            logoUrl = pick("wheel-hd", "wheel", maxWidth = 640)
        )
        return art.takeIf { it.gridUrl != null || it.heroUrl != null || it.wideGridUrl != null }
    }

    /**
     * Details for the details window. ScreenScraper has no playtime data, so
     * those fields stay empty here (IGDB can fill them in). Its rating is
     * out of 20 — scaled to 0-100 to match the score tile.
     */
    suspend fun fetchMetadata(c: ScreenScraperCredentials, game: Game): GameMetadata? {
        val jeu = lookup(c, game) ?: return null

        val title = regional(jeu.arr("noms"))
        val summary = inLanguage(jeu.arr("synopsis"))
        val year = regional(jeu.arr("dates"))?.take(4)?.toIntOrNull()
        val rating = jeu.obj("note")?.str("text")?.toDoubleOrNull()
        val developer = jeu.obj("developpeur")?.str("text")
        val publisher = jeu.obj("editeur")?.str("text")
        val genres = jeu.arr("genres")
            ?.mapNotNull { (it as? JsonObject)?.let { g -> inLanguage(g.arr("noms")) } }
            .orEmpty()
            .distinct()

        if (summary == null && year == null && rating == null && genres.isEmpty() && developer == null) return null
        return GameMetadata(
            title = title,
            summary = summary,
            releaseYear = year,
            criticScore = rating?.let { Math.round(it * 5).toInt() }?.coerceIn(0, 100),
            criticCount = null,
            genres = genres,
            developer = developer,
            hastilyHours = null,
            normallyHours = null,
            completelyHours = null,
            publisher = publisher
        )
    }

    /**
     * Update 305: what a generated case back may print, from this game's own record (matched by checksum / name, only when
     * sure — isConfidentMatch): its age ratings (ScreenScraper's "classifications": USK, PEGI, ESRB…), publisher,
     * developer, year and players. Null when nothing matched; throws when the look-up itself failed (network).
     */
    suspend fun packagingFacts(c: ScreenScraperCredentials, game: Game): PackagingFacts? {
        val found = lookup(c, game)
        if (found == null && lookupOutcome[game.stableKey] == OUTCOME_OFFLINE) throw java.io.IOException("ScreenScraper offline")
        val jeu = found?.takeIf { isConfidentMatch(it, game) } ?: return null
        val ratings = jeu.arr("classifications")?.mapNotNull { e ->
            (e as? JsonObject)?.let { o -> PackagingFactsStore.rating(o.str("type"), o.str("text"), "ScreenScraper") }
        }.orEmpty().distinctBy { it.system }
        val f = PackagingFacts(
            ratings = ratings,
            publisher = jeu.obj("editeur")?.str("text")?.trim()?.takeIf { it.isNotEmpty() },
            developer = jeu.obj("developpeur")?.str("text")?.trim()?.takeIf { it.isNotEmpty() },
            year = regional(jeu.arr("dates"))?.take(4)?.toIntOrNull(),
            players = jeu.obj("joueurs")?.str("text")?.trim()?.takeIf { it.isNotEmpty() },
            source = "ScreenScraper"
        )
        return f.takeIf { it.ratings.isNotEmpty() || it.publisher != null || it.developer != null || it.year != null || it.players != null }
    }

    /** In-game screenshots (and title/fan art) for the details window's media row. */
    suspend fun screenshots(c: ScreenScraperCredentials, game: Game): List<String> {
        val jeu = lookup(c, game)?.takeIf { isConfidentMatch(it, game) } ?: return emptyList()
        val medias = jeu.arr("medias")?.mapNotNull { it as? JsonObject } ?: return emptyList()
        return listOf("ss", "sstitle", "fanart").flatMap { type ->
            medias.filter { it.str("type") == type }
                .sortedBy { regionRank(it.str("region")) }
                .take(1)
                .mapNotNull { it.str("url") }
                .map { url -> if ("mediaJeu.php" in url && "maxwidth" !in url) "$url&maxwidth=640" else url }
        }
    }

    /** The physical game: box front / back, 3D box and the disc or cartridge,
     * as (label, address) pairs — for the details window. */
    suspend fun physicalMedia(c: ScreenScraperCredentials, game: Game): List<Pair<String, String>> {
        val found = lookup(c, game)
        // (Update 205: a match that isn't sure enough is reported as such.)
        if (found != null && !isConfidentMatch(found, game)) lookupOutcome[game.stableKey] = OUTCOME_UNSURE
        val jeu = found?.takeIf { isConfidentMatch(it, game) } ?: return emptyList()
        val medias = jeu.arr("medias")?.mapNotNull { it as? JsonObject } ?: return emptyList()
        // Update 208: the game's own region first (a PAL game's PAL box, back and spine — its file name's region,
        // ManualLinks.regionOrder), and the whole set from the region its box front came from where that region has them,
        // so front, back and spine are one edition. They were each picked World / US first on their own: a European Ben 10
        // PSP game got the US box, with ScreenScraper's flat green stand-in for its US back.
        val order = ManualLinks.regionOrder(game)
        fun rank(r: String?): Int = order.indexOf(r?.lowercase()).let { if (it >= 0) it else 50 + regionRank(r) }
        val boxRegion = medias.filter { it.str("type") == "box-2D" }.minByOrNull { rank(it.str("region")) }?.str("region")?.lowercase()
        fun setRank(r: String?): Int = if (boxRegion != null && r?.lowercase() == boxRegion) -1 else rank(r)
        return listOf(
            "box-2D" to "Box",
            "box-2D-back" to "Back of the box",
            "box-3D" to "Box (3D)",
            "support-2D" to "Disc / cartridge",
            // The case's spine (update 92): the Game shelf stands each game on its own scraped spine.
            "box-2D-side" to "Spine",
            // Just the printed label: what the drawn cartridge / disc wears (PhysicalMedia).
            "support-texture" to "Disc label",
            // The whole case scanned flat, back | spine | front (update 101): the Game shelf's spines and the cases'
            // fronts are cut from it (BoxTexture.kt) when there's no separate spine / front scan.
            "box-texture" to "Box (full scan)"
        ).mapNotNull { (type, label) ->
            val best = medias.filter { it.str("type") == type }.minByOrNull { setRank(it.str("region")) }
            val url = best?.str("url") ?: return@mapNotNull null
            // The full scan is fetched bigger: the spine is only a few percent of its width.
            val max = if (type == "box-texture") 1600 else 640
            label to (if ("mediaJeu.php" in url && "maxwidth" !in url) "$url&maxwidth=$max" else url)
        }
    }

    private var systemListCache: com.google.gson.JsonArray? = null

    /**
     * A platform's own artwork from ScreenScraper's system list (Platform Options › Scrape platform media):
     * the logo, a photo of the console, fan art, an intro clip, plus its maker and start year.
     * Null when the platform is unknown there or the list couldn't be fetched.
     */
    suspend fun platformMedia(c: ScreenScraperCredentials, platform: String): PlatformInfo.PlatformMedia? {
        val id = SYSTEM_IDS[platform] ?: SYSTEM_IDS[ConsoleNames.known(platform)] ?: return null
        val list = systemListCache ?: throttled {
            val r = api.systemList(baseParams(c))
            if (!r.isSuccessful) return@throttled null
            parseJson(r.body()?.string().orEmpty())?.obj("response")?.arr("systemes")
        }?.also { systemListCache = it } ?: return null
        val system = list.mapNotNull { it as? JsonObject }.firstOrNull { it.str("id")?.toIntOrNull() == id } ?: return null
        val medias = system.arr("medias")?.mapNotNull { it as? JsonObject }.orEmpty()
        fun best(vararg types: String): String? = types.firstNotNullOfOrNull { type ->
            medias.filter { it.str("type") == type }.minByOrNull { regionRank(it.str("region")) }?.str("url")
        }
        return PlatformInfo.PlatformMedia(
            logo = best("wheel", "logo-monochrome", "logo-svg"),
            photo = best("photo", "illustration", "BoitierConsole3D"),
            fanart = best("fanart", "screenmarquee"),
            video = best("video-normalized", "video"),
            maker = system.str("compagnie")?.uppercase(),
            year = system.str("datedebut")?.take(4)?.toIntOrNull()
        )
    }

    /**
     * The scanned game manual (PDF), best region first, when ScreenScraper has one. Update 202: its region picked for the
     * game (ManualLinks.regionOrder), noted in ManualLinks, and returned without the login (add it with [withLogin] to
     * download). A lookup already made for the game's art or scans is reused (no new request).
     */
    suspend fun manualUrl(c: ScreenScraperCredentials, game: Game): String? {
        val jeu = lookup(c, game)
        val url = jeu?.takeIf { isConfidentMatch(it, game) }?.let { manualFrom(it, game) }
        if (jeu != null) ManualLinks.note(game.stableKey, url)
        return url
    }

    /** A short gameplay clip for the video preview — the "normalized" version
     * (smaller, consistent format) when ScreenScraper has one. */
    suspend fun videoUrl(c: ScreenScraperCredentials, game: Game): String? {
        val jeu = lookup(c, game)?.takeIf { isConfidentMatch(it, game) } ?: return null
        val medias = jeu.arr("medias")?.mapNotNull { it as? JsonObject } ?: return null
        return (medias.firstOrNull { it.str("type") == "video-normalized" }
            ?: medias.firstOrNull { it.str("type") == "video" })?.str("url")
    }

    /** Text from a [{region, text}] list, best region first. */
    /**
     * Whether ScreenScraper's match can be trusted for pictures and clips.
     * Small ROMs are matched by checksum, which is exact. Big disc images are
     * matched by file name and size only, which often lands on the wrong game
     * — there the game's name has to agree with the file's too.
     */
    /** Update 231 (#39): false when ScreenScraper's game is on another console than [game]'s (when both are known). */
    private fun sameSystem(jeu: JsonObject, game: Game): Boolean {
        val wanted = systemId(game) ?: return true
        val theirs = jeu.obj("systeme")?.str("id")?.toIntOrNull() ?: return true
        // (838, D693: a colour game in the plain console's folder, or the other way round, is no other console's game.)
        return theirs == wanted || SISTERS.any { wanted in it && theirs in it }
    }

    private suspend fun isConfidentMatch(jeu: JsonObject, game: Game): Boolean {
        // (Update 231, #39: never another console's release of the same name.)
        if (!sameSystem(jeu, game)) return false
        // (Update 238, #111: a ROM hack's scans, clips and manual only from its own entry, never the base game's.)
        if (!isHacksOwn(jeu, game)) return false
        // File checks off the main thread (update 91).
        val length = withContext(Dispatchers.IO) { romFileFor(game)?.length() } ?: return false
        // (Update 338: one found by its name always has its name checked — no checksum vouched for it.)
        if (length <= MAX_HASH_BYTES && jeu.get(BY_NAME) == null) return true
        val theirs = jeu.arr("noms")?.mapNotNull { (it as? JsonObject)?.str("text") }.orEmpty()
        val ours = words(game.name)
        if (ours.isEmpty()) return true
        return theirs.any { name ->
            val w = words(name)
            w.isNotEmpty() && ours.count { it in w } >= (ours.size + 1) / 2
        }
    }

    private fun words(name: String): Set<String> =
        plain(name).replace(Regex("[(\\[][^)\\]]*[)\\]]"), " ")
            .lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length > 1 && it !in setOf("the", "of", "and", "disc") }
            .toSet()

    private fun regional(list: com.google.gson.JsonArray?): String? =
        list?.mapNotNull { it as? JsonObject }
            ?.filter { !it.str("text").isNullOrBlank() }
            ?.minByOrNull { regionRank(it.str("region")) }
            ?.str("text")

    /** Text from a [{langue, text}] list, English first. */
    private fun inLanguage(list: com.google.gson.JsonArray?): String? {
        val entries = list?.mapNotNull { it as? JsonObject }?.filter { !it.str("text").isNullOrBlank() } ?: return null
        return (entries.firstOrNull { it.str("langue") == "en" } ?: entries.firstOrNull())?.str("text")
    }

    /** Multi-disc .m3u entries are scraped by their first disc. */
    private fun romFileFor(game: Game): File? {
        val path = game.romPath ?: return null
        val file = File(path)
        if (!file.extension.equals("m3u", true)) return file.takeIf { it.isFile }
        return runCatching {
            file.readLines().map { it.trim() }.firstOrNull { it.isNotEmpty() && !it.startsWith("#") }
                ?.let { line -> File(line).let { if (it.isAbsolute) it else File(file.parentFile, line) } }
        }.getOrNull()?.takeIf { it.isFile }
    }

    private suspend fun md5Of(file: File): String? = withContext(Dispatchers.IO) {
        runCatching {
            val md = MessageDigest.getInstance("MD5")
            file.inputStream().use { input ->
                val buf = ByteArray(256 * 1024)
                while (true) {
                    val n = input.read(buf)
                    if (n < 0) break
                    md.update(buf, 0, n)
                }
            }
            md.digest().joinToString("") { "%02x".format(it) }
        }.getOrNull()
    }

    // (Batch 517: every address in an answer loses its credentials before anything reads it — SsMedia.)
    private fun parseJson(body: String): JsonObject? =
        runCatching { gson.fromJson(SsMedia.cleanText(body), JsonObject::class.java) }.getOrNull()

    private fun JsonObject.obj(key: String): JsonObject? = get(key)?.takeIf { it.isJsonObject }?.asJsonObject
    private fun JsonObject.str(key: String): String? = get(key)?.takeIf { it.isJsonPrimitive }?.asString
    private fun JsonObject.arr(key: String): com.google.gson.JsonArray? =
        get(key)?.takeIf { it.isJsonArray }?.asJsonArray

    /** World, then English-speaking regions, then Europe/Japan, then anything. */
    private fun regionRank(region: String?): Int = when (region?.lowercase()) {
        "wor" -> 0
        "us" -> 1
        "uk" -> 2
        "eu" -> 3
        "ss" -> 4
        "jp" -> 5
        null, "" -> 6
        else -> 7
    }

    private fun explainError(code: Int, body: String): String {
        // (Batch 517: Voltcap's service explains its own refusals — switched off, too many requests, busy, timed out.)
        VoltcapService.messageOf(body)?.let { return "ScreenScraper (through Voltcap's service): $it" }
        val detail = body.trim().take(140)
        return when (code) {
            400 -> "ScreenScraper rejected the request: $detail"
            401 -> "ScreenScraper is busy and closed to non-members right now — try again later."
            // (Update 516: ScreenScraper answers 403 for a wrong developer key AND for a wrong account login — its own text tells
            // which, so it is shown; with Voltcap's built-in key it is almost always the person's username / password.)
            403 -> when {
                detail.contains("veloppeur", true) || detail.contains("developer", true) -> "ScreenScraper didn't accept this app's developer key ($detail)."
                ScreenScraperDevKey.builtIn != null -> "ScreenScraper didn't accept that username or password${if (detail.isNotEmpty()) " ($detail)" else ""}."
                else -> "Developer ID or password not accepted by ScreenScraper${if (detail.isNotEmpty()) " ($detail)" else ""}."
            }
            404 -> "ScreenScraper didn't recognise that account."
            423 -> "ScreenScraper's API is temporarily closed — try again later."
            426 -> "ScreenScraper has blocked this app's developer ID."
            429, 430, 431 -> "ScreenScraper quota reached for today — it resets daily."
            else -> "ScreenScraper answered $code: $detail"
        }
    }

    companion object {
        private const val MIN_GAP_MS = 1200L
        private const val MAX_HASH_BYTES = 64L * 1024 * 1024
        /** Update 338: set on a record found by the game's name ([searchByName]). */
        private const val BY_NAME = "voltcap_by_name"

        /** Shelf platform names → ScreenScraper system IDs. The ID narrows
         * the search to the right console; unknown platforms still work by
         * filename, just less precisely. */
        fun systemId(game: Game): Int? {
            val key = ConsoleNames.known(game.platform)
            val color = game.romPath?.substringAfterLast('.', "")?.lowercase()
            return when {
                key == "WonderSwan" && color == "wsc" -> SYSTEM_IDS["WonderSwanColor"]
                key == "NeoGeoPocket" && color == "ngc" -> SYSTEM_IDS["NeoGeoPocketColor"]
                else -> SYSTEM_IDS[game.platform] ?: SYSTEM_IDS[key] ?: SYSTEM_IDS[ConsoleNames.family(key)]
            }
        }
        /** Systems ScreenScraper splits that Voltcap (or a ROM folder) keeps together. */
        private val SISTERS = listOf(setOf(45, 46), setOf(25, 82), setOf(9, 10), setOf(3, 106), setOf(31, 105, 114))

        val SYSTEM_IDS = mapOf(
            // (838, D693; the numbers as ES-DE has them from ScreenScraper's own list)
            "WonderSwanColor" to 46, "NeoGeoPocketColor" to 82, "FDS" to 106, "SG1000" to 109, "Odyssey2" to 104, "ChannelF" to 80, "Supervision" to 207, "MegaDuck" to 90,
            "Genesis" to 1, "MasterSystem" to 2, "NES" to 3, "SNES" to 4,
            "GB" to 9, "GBC" to 10, "VirtualBoy" to 11, "GBA" to 12,
            "GameCube" to 13, "N64" to 14, "NDS" to 15, "Wii" to 16, "3DS" to 17,
            "SegaCD" to 20, "Saturn" to 22, "Dreamcast" to 23,
            "NeoGeoPocket" to 25, "Atari2600" to 26, "PCEngine" to 31,
            "WonderSwan" to 45, "PS1" to 57, "PS2" to 58, "PSP" to 61,
            "Arcade" to 75, "NeoGeo" to 142,
            // (Update 231, #39: Switch and Wii U games were searched by name across every console — big ROMs send no
            // checksum — so a Wii U / 3DS release with the same name was taken, and its box, cartridge and label were drawn
            // on the Switch game.)
            "Switch" to 225, "WiiU" to 18,
            // (837, D654: the consoles still missing, the same way. Left out are the ones ScreenScraper splits over several systems -
            // MSX / MSX2, the Amigas, DOS / Windows, ScummVM: a game filed under the other one would be refused.)
            "GameGear" to 21, "32X" to 19, "PS3" to 59, "PS4" to 60, "PSVita" to 62, "Xbox" to 32, "Xbox360" to 33,
            "Lynx" to 28, "Jaguar" to 27, "Atari7800" to 41, "3DO" to 29, "C64" to 66, "NeoGeoCD" to 70, "ColecoVision" to 48,
            "Intellivision" to 115, "Vectrex" to 102, "PokemonMini" to 211, "PICO8" to 234, "Naomi" to 56, "Atomiswave" to 53
        )
    }
}

/**
 * Remembered video addresses per game (Game.stableKey). An empty string means
 * "asked, ScreenScraper has none" — so a game is only ever looked up once.
 */
class VideoUrlStore(context: Context) {
    private val prefs = context.getSharedPreferences("video_urls", Context.MODE_PRIVATE)

    // (837, D663: "" from before could also mean the network was off when the game was looked up - those are asked once more.)
    fun get(stableKey: String): String? = prefs.getString(stableKey, null)?.takeIf { it.isNotEmpty() }?.let { if (it == NONE) "" else it }

    /** What a look-up found. [outcome] ([ScreenScraperRepository.lookupOutcome]): "none" is only kept when ScreenScraper really answered. */
    fun put(stableKey: String, url: String?, outcome: String?) {
        if (url == null && outcome !in setOf(OUTCOME_FOUND, OUTCOME_UNKNOWN, OUTCOME_UNSURE)) return
        prefs.edit().putString(stableKey, url ?: NONE).apply()
    }

    private companion object { const val NONE = "none" }
    fun clear() = prefs.edit().clear().apply()
}

/** Update 205: [ScreenScraperRepository.lookupOutcome]'s plain answers. */
const val OUTCOME_FOUND = "Found"
const val OUTCOME_UNKNOWN = "Not on ScreenScraper"
const val OUTCOME_UNSURE = "No sure match"
const val OUTCOME_OFFLINE = "No connection"

/**
 * Batch 520: what to tell the person when a ScreenScraper look-up came back empty because of the server, not because the
 * game is unknown ([outcome] = [ScreenScraperRepository.lookupOutcome]). Null: nothing went wrong (not found / found) — the
 * usual "found nothing" note applies. Before, a timeout or a rate limit read "found nothing — try another name".
 */
fun screenScraperFailureNote(outcome: String?): String? {
    if (outcome == null) return null
    if (outcome == OUTCOME_OFFLINE) return "ScreenScraper didn't answer — it can take up to a minute when it's busy. Try again in a moment."
    val code = Regex("""^ScreenScraper answered (\d{3})""").find(outcome)?.groupValues?.get(1)?.toIntOrNull() ?: return null
    return when (code) {
        401, 403 -> "ScreenScraper refused the account — check your username and password (Settings › Accounts)."
        423 -> "ScreenScraper is closed for maintenance. Try again later."
        426 -> "ScreenScraper wants a newer Voltcap. Check for an update."
        429, 430, 431 -> "ScreenScraper's limit for your account is reached for now (requests or threads). Try again later — your free account's daily quota resets each day."
        503 -> "ScreenScraper (or Voltcap's service) is busy right now. Try again in a minute."
        504 -> "ScreenScraper didn't answer in time — it can be very slow when busy. Try again in a minute."
        else -> "ScreenScraper answered with an error ($code). Try again later."
    }
}

/**
 * Batch 520: whether an artwork look-up counts as "asked" (the automatic runs then leave the game alone for two weeks). Not when
 * nothing was found because ScreenScraper itself failed ([ssOutcome] is a server problem, [screenScraperFailureNote]).
 */
fun artAskCounts(found: Boolean, ssOutcome: String?): Boolean = found || screenScraperFailureNote(ssOutcome) == null
