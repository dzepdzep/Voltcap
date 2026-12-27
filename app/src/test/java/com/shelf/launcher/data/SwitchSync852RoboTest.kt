package com.shelf.launcher.data

import android.content.Context
import com.shelf.launcher.data.SwitchSaves.Do
import com.shelf.launcher.data.SwitchSaves.Settle
import com.shelf.launcher.data.SwitchSaves.Sides
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.security.MessageDigest

/**
 * 852 (D747): a Switch save comes from one device whole. The rule itself, then the real sync against a pretend Drive (EMULATED: no Google,
 * no Peanuts Native; the hardware check is HW-62).
 */
@RunWith(RobolectricTestRunner::class)
class SwitchSync852RoboTest {
    private val id = "0100F2C0115B6000"
    private val app: Context get() = RuntimeEnvironment.getApplication()

    private fun plan(vararg f: Pair<String, Sides>) = SwitchSaves.plan(mapOf(*f))

    @Test fun oneSidedChangesGoTheirWay() {
        assertEquals(mapOf("a" to Do.SAME, "b" to Do.SEND, "new" to Do.SEND), plan("a" to Sides("1", "1", "1"), "b" to Sides("3", "2", "2"), "new" to Sides("9", null, null)))
        assertEquals(mapOf("a" to Do.FETCH, "new" to Do.FETCH), plan("a" to Sides("1", "2", "1"), "new" to Sides(null, "9", null)))
        assertEquals("the app was installed again: all of it comes back", setOf(Do.FETCH), plan("a" to Sides(null, "1", "1"), "b" to Sides(null, "2", "1", gone = true)).values.toSet())
        assertEquals("the game took b away: not fetched", mapOf("a" to Do.SEND, "b" to Do.AWAY), plan("a" to Sides("2", "1", "1"), "b" to Sides(null, "1", "1")))
        assertEquals("away since long, and nothing done here: the newer save comes whole", mapOf("a" to Do.FETCH, "b" to Do.FETCH), plan("a" to Sides("1", "2", "1"), "b" to Sides(null, "2", "1", gone = true)))
    }

    @Test fun changedOnBothSidesAsksForAllOfIt() {
        // The three that used to be mixed: b away here and changed there; the same with a changed here; each side has a file of its own.
        for (f in listOf(
            mapOf("a" to Sides("1", "2", "1"), "b" to Sides(null, "2", "1")),
            mapOf("a" to Sides("2", "1", "1"), "b" to Sides(null, "2", "1")),
            mapOf("a" to Sides("1", "2", null), "b" to Sides("5", null, null), "c" to Sides(null, "6", null)),
            mapOf("a" to Sides("1", "1", null), "b" to Sides("5", null, null), "c" to Sides(null, "6", null)),
            mapOf("a" to Sides("1", "1", "1"), "b" to Sides("d41d8cd98f00b204e9800998ecf8427e", "2", "2")),
        )) assertEquals("$f", setOf(Do.ASK), SwitchSaves.plan(f).values.toSet() - Do.SAME)
    }

    /** Every small save there can be: what comes of it is one side's save, or a question. */
    @Test fun neverAMixtureWhateverTheFiles() {
        val v = listOf(null, "1", "2"); var asked = 0; var n = 0
        val sides = v.flatMap { h -> v.flatMap { d -> v.flatMap { l -> listOf(false, true).filter { !it || l != null }.map { g -> Sides(h, d, l, g) } } } }
        for (a in sides) for (b in sides) {
            val f = mapOf("a" to a, "b" to b); n++
            val p = SwitchSaves.plan(f).values.toSet()
            assertTrue("$f: $p", !(Do.SEND in p && Do.FETCH in p) && !(Do.ASK in p && (Do.SEND in p || Do.FETCH in p || Do.AWAY in p)))
            // Fetching leaves exactly Drive's save here.
            if (Do.FETCH in p) for ((rel, x) in f) assertEquals("$f", x.drive, if (SwitchSaves.plan(f)[rel] == Do.FETCH) x.drive else x.here)
            // Sending changes nothing here, and every file here is in Drive after it.
            if (Do.SEND in p) for ((rel, x) in f) if (x.here != null) assertTrue("$f", SwitchSaves.plan(f)[rel] in setOf(Do.SEND, Do.SAME))
            if (Do.ASK in p) asked++
            for (drive in listOf(true, false)) for ((rel, s) in SwitchSaves.settle(f, drive)) {
                val x = f.getValue(rel)
                val after = when (s) { Settle.FETCH, Settle.PARK_FETCH -> x.drive; Settle.PARK_REMOVE, Settle.PARK_AWAY -> null; else -> x.here }
                assertEquals("$f settled for ${if (drive) "Drive" else "here"}", if (drive) x.drive else x.here, after)
            }
        }
        assertTrue("$asked of $n ask", asked in 1 until n)
    }

    // ---- the real sync ----

    private class Item(val id: String, var name: String, val parent: String, val folder: Boolean, var data: ByteArray, var at: String, var device: String?)
    private val items = LinkedHashMap<String, Item>()
    private val uploads = HashMap<String, JSONObject>()
    private var serial = 0
    private var downloadsLeft = Int.MAX_VALUE
    private lateinit var saves: File

    private fun md5(b: ByteArray) = MessageDigest.getInstance("MD5").digest(b).joinToString("") { "%02x".format(it) }
    private fun json(i: Item) = JSONObject().put("id", i.id).put("name", i.name).put("mimeType", if (i.folder) "application/vnd.google-apps.folder" else "application/octet-stream")
        .put("md5Checksum", md5(i.data)).put("modifiedTime", i.at).put("size", "${i.data.size}").apply { i.device?.let { put("appProperties", JSONObject().put("device", it)) } }

    private fun answer(r: Request): Response {
        fun say(code: Int, body: ByteArray, location: String? = null) = Response.Builder().request(r).protocol(Protocol.HTTP_1_1).code(code).message("x")
            .apply { location?.let { header("Location", it) } }.body(body.toResponseBody("application/json".toMediaType())).build()
        fun say(o: JSONObject) = say(200, o.toString().toByteArray())
        val sent = r.body?.let { b -> okio.Buffer().also { b.writeTo(it) }.readByteArray() }
        val u = r.url; val last = u.pathSegments.last()
        if (u.host == "session") {
            val meta = uploads.remove(last)!!
            val old = meta.optString("existing").takeIf { it.isNotEmpty() }?.let { items.getValue(it) }
            val it2 = old ?: Item("f${++serial}", meta.getString("name"), meta.getJSONArray("parents").getString(0), false, ByteArray(0), "", null).also { items[it.id] = it }
            it2.data = sent!!; it2.at = meta.getString("modifiedTime"); it2.device = meta.getJSONObject("appProperties").getString("device")
            return say(json(it2))
        }
        if (u.encodedPath.startsWith("/upload/")) {
            val meta = JSONObject(String(sent!!)); if (last != "files") meta.put("existing", last)
            val s = "s${++serial}"; uploads[s] = meta; return say(200, ByteArray(0), "https://session/$s")
        }
        if (last != "files") {
            val i = items[last] ?: return say(404, "{}".toByteArray())
            if (u.queryParameter("alt") != "media") return say(json(i))
            if (downloadsLeft-- <= 0) throw DriveOffline(java.io.IOException("the network went away"))
            return say(200, i.data)
        }
        if (r.method == "POST") {
            val m = JSONObject(String(sent!!))
            val i = Item("d${++serial}", m.getString("name"), m.getJSONArray("parents").getString(0), true, ByteArray(0), "2026-01-01T00:00:00.000Z", null); items[i.id] = i; return say(json(i))
        }
        val q = u.queryParameter("q")!!
        val parent = Regex("'([^']*)' in parents").find(q)!!.groupValues[1]; val name = Regex("name='([^']*)'").find(q)?.groupValues?.get(1)
        return say(JSONObject().put("files", JSONArray(items.values.filter { it.parent == parent && (name == null || it.name == name) }.map { json(it) })))
    }

    @Before fun drive() {
        saves = File(app.cacheDir, "Peanuts saves").apply { deleteRecursively(); mkdirs() }
        DriveClient.pretend = ::answer
        CloudSync.updateSettings(app) { it.copy(connected = true, syncSaves = true, syncLauncherData = false, folders = listOf(SyncFolder("Peanuts", saves.path, kind = SaveKind.SWITCH.name))) }
    }
    @After fun noDrive() { DriveClient.pretend = null; CloudSync.updateSettings(app) { CloudSyncSettings() } }

    private fun play(vararg f: Pair<String, String?>) = f.forEach { (n, t) ->
        val x = File(saves, "$id/$n")
        if (t == null) x.delete() else { x.parentFile!!.mkdirs(); x.writeText(t); x.setLastModified(System.currentTimeMillis() - 60_000 + serial++) }
    }
    private fun here() = File(saves, id).walk().filter { it.isFile }.associate { it.relativeTo(File(saves, id)).path to it.readText() }.toSortedMap()
    private fun cloud() = items.values.filter { !it.folder && it.name.startsWith("$id/") }.associate { it.name.substringAfter('/') to String(it.data) }.toSortedMap()
    /** The other handheld has played and sent its save. */
    private fun other(vararg f: Pair<String, String>) = f.forEach { (n, t) ->
        val at = DriveClient.formatTime(System.currentTimeMillis() + 1000)
        val i = items.values.firstOrNull { it.name == "$id/$n" }
        if (i != null) { i.data = t.toByteArray(); i.at = at; i.device = "Other" }
        else items["o${++serial}"] = Item("o$serial", "$id/$n", items.values.first { it.folder && it.name == "Peanuts" }.id, false, t.toByteArray(), at, "Other")
    }
    private fun sync(): SyncOutcome = runBlocking { CloudSync.sync(app) }.also { assertTrue("$it", it.ok) }
    private fun open() = CloudSync.state.value.conflicts
    private fun choose(c: ConflictChoice): SyncOutcome = runBlocking { CloudSync.resolveConflicts(app, c) }
    private fun aside(): List<String> = listOf(File(android.os.Environment.getExternalStorageDirectory(), "Voltcap/Sync conflicts"), File(app.getExternalFilesDir(null), "Sync conflicts"))
        .flatMap { d -> d.walk().filter { it.isFile }.map { it.readText() } }

    @Test fun aFileTheGameTookAwayNeverMakesAMixture() {
        play("main" to "A1", "slot1" to "A1s"); sync(); assertEquals(mapOf("main" to "A1", "slot1" to "A1s"), cloud())
        // Taken away here, the same save played on over there: asked, not half fetched.
        play("slot1" to null); other("main" to "B2", "slot1" to "B2s"); sync()
        assertEquals(mapOf("main" to "A1"), here()); assertEquals(1, open().size)
        assertTrue(choose(ConflictChoice.USE_DRIVE).ok); assertEquals(mapOf("main" to "B2", "slot1" to "B2s"), here()); assertTrue("A1" in aside())
        sync(); assertEquals(cloud(), here()); assertEquals(0, open().size)
        // Taken away and synced; later a newer save from the other one comes whole, with that file, and nobody is asked.
        play("slot1" to null, "main" to "A3"); sync(); assertEquals(mapOf("main" to "A3"), here()); assertEquals("A3", cloud()["main"])
        sync(); assertEquals("it doesn't creep back", mapOf("main" to "A3"), here())
        other("main" to "B4", "slot1" to "B4s"); sync(); assertEquals(mapOf("main" to "B4", "slot1" to "B4s"), here()); assertEquals(0, open().size)
    }

    @Test fun theChoiceIsForTheWholeSaveAndStays() {
        play("main" to "A", "slotA" to "As"); sync(); val before = cloud()
        // First sync of two handhelds that both have the game: a file each of its own.
        items.values.removeAll { it.name.startsWith("$id/") }; app.filesDir.resolve("cloud_sync").deleteRecursively()
        assertEquals(mapOf("main" to "A", "slotA" to "As"), before); other("main" to "B", "slotB" to "Bs")
        sync(); assertEquals("one question for one save", 1, open().size); assertEquals(mapOf("main" to "A", "slotA" to "As"), here()); assertEquals(mapOf("main" to "B", "slotB" to "Bs"), cloud())
        assertTrue(choose(ConflictChoice.KEEP_LOCAL).ok)
        repeat(3) { sync(); assertEquals(mapOf("main" to "A", "slotA" to "As"), here()); assertEquals(0, open().size) }
        assertEquals("A", cloud()["main"]); assertEquals("As", cloud()["slotA"]); assertTrue("B" in aside() && "Bs" in aside())
    }

    @Test fun drivesSaveTakesTheFilesOnlyThisDeviceHadAwayAndKeepsACopy() {
        sync(); play("main" to "A", "slotA" to "As"); other("main" to "B", "slotB" to "Bs"); sync(); assertEquals(1, open().size)
        // The connection drops half way: nothing here has changed, and the question is still there.
        downloadsLeft = 1; assertTrue(!choose(ConflictChoice.USE_DRIVE).ok); assertEquals(mapOf("main" to "A", "slotA" to "As"), here()); assertEquals(1, open().size)
        downloadsLeft = Int.MAX_VALUE; assertTrue(choose(ConflictChoice.USE_DRIVE).ok)
        repeat(3) { sync(); assertEquals(mapOf("main" to "B", "slotB" to "Bs"), here()); assertEquals(0, open().size) }
        assertTrue("A" in aside() && "As" in aside()); assertEquals(mapOf("main" to "B", "slotB" to "Bs"), cloud())
    }

    @Test fun anInstalledAgainAppGetsItsWholeSaveBack() {
        play("main" to "A", "slot" to "s"); sync(); File(saves, id).deleteRecursively(); sync()
        assertEquals(mapOf("main" to "A", "slot" to "s"), here()); assertEquals(0, open().size)
    }
}
