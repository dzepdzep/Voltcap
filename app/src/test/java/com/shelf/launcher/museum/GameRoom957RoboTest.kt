package com.shelf.launcher.museum

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** 957: a console's own room made for real; with VOLTCAP_ROOMS=PS2,N64 (or ALL) it is written to app/build/rooms957 for tools/museum/shot.mjs (CLOUD RENDER). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GameRoom957RoboTest {
    private val names = listOf("Castle of Embers", "Cloud Garden", "Deep Blue Drift", "Desert Road", "Frost Peak", "Lantern Night", "Moonlit Harbor", "Neon Alley", "Pine Valley", "Robot Parade", "Star Courier", "Sunset Circuit",
        "The Lantern Keeper's Very Long Journey Home", "Tide Tactics", "Copper City", "Kite Kingdom")
    private fun cover(i: Int, aspect: Float): Bitmap {
        val h = 420; val w = (h * aspect).toInt(); val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(b); val p = Paint(Paint.ANTI_ALIAS_FLAG); val hue = i * 47f % 360
        p.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), Color.HSVToColor(floatArrayOf(hue, 0.5f, 0.95f)), Color.HSVToColor(floatArrayOf((hue + 50) % 360, 0.75f, 0.35f)), Shader.TileMode.CLAMP); c.drawPaint(p); p.shader = null
        p.color = Color.argb(230, 255, 244, 214); c.drawCircle(w * 0.66f, h * 0.42f, w * 0.16f, p)
        repeat(4) { k -> p.color = Color.HSVToColor(floatArrayOf((hue + 60 + k * 12) % 360, 0.6f, 0.5f - k * 0.1f)); val y = h * (0.62f + k * 0.1f); c.drawPath(android.graphics.Path().apply { moveTo(0f, y); for (x in 0..8) lineTo(w * x / 8f, y + 40 * kotlin.math.sin((x + k * 2 + i) * 0.9f)); lineTo(w.toFloat(), h.toFloat()); lineTo(0f, h.toFloat()); close() }, p) }
        GameRoomArt.words(c, names[i % names.size].uppercase(), android.graphics.RectF(0f, h * 0.02f, w.toFloat(), h * 0.34f), Color.WHITE, h * 0.085f)
        return b
    }

    private fun at(m: Mesh) = m.place?.let { ",\"place\":[${it.joinToString()}]" } ?: ""

    private fun write(platform: String, count: Int, style: MuseumStyle) {
        val ctx = RuntimeEnvironment.getApplication()
        val spec = com.shelf.launcher.ui.CaseCatalog.of(platform, com.shelf.launcher.ui.CaseRegion.US)!!
        val games = (0 until count).map { Boxed("$it", names[it % names.size] + if (it >= names.size) " ${it / names.size + 1}" else "", spec.wMm, spec.hMm, spec.tMm, spec.plastic) }
        val plan = GameRoomPlan(games); val full = true
        val sheet = ShelfSheet(plan, 2048)
        val covers = (0 until names.size).map { cover(it, spec.aspect) }
        fun side(i: Int) = com.shelf.launcher.ui.CaseSpines.paint(ctx, platform, com.shelf.launcher.ui.CaseRegion.US, games[i].title, com.shelf.launcher.ui.CaseSpines.width(spec.depth), covers[i % covers.size], null)
            ?: com.shelf.launcher.ui.consoleSpine(ctx, platform, games[i].title, spec.depth)
        fun front(i: Int) = GameRoomArt.front(games[i].title, covers[i % covers.size], spec.aspect, spec.plastic or (0xFF shl 24), if (spec.cardboard) 0f else 0.014f, 512)
        plan.places.indices.forEach { i -> val b = if (plan.fronts) front(i) else side(i); sheet.put(i, b) }
        var sculpt: Sculpt? = null
        val set = TvSet.of(com.shelf.launcher.data.PlatformInfo.year(platform) ?: 2020); val tube = set.tube
        val meshes = ConsoleModels.of(platform, ctx.assets).let { c -> sculpt = c?.sculpt; GameRoomMesh(plan, style, full, set, c).build(sheet.atlas) }
        val logo = com.shelf.launcher.data.ConsoleArt.nameFor(platform)?.let { BitmapFactory.decodeFile("src/main/assets/console_hw/$it.webp") }
        val pics = mutableMapOf(GameRoomMesh.SHELF to sheet.picture, GameRoomMesh.SIGN to GameRoomArt.sign(com.shelf.launcher.data.ConsoleNames.label(platform), full), GameRoomMesh.SCREEN to GameRoomArt.screen(if (count % 2 == 0) cover(2, if (tube) 1.333f else 1.777f) else null, logo, platform, 0xFF2B55C0.toInt(), tube, full)).apply { sculpt?.let { putAll(it.pictures(2048)) } }
        val mats = MuseumPack.materials(MuseumStyle.WOOD, full) + MuseumPack.materials(style, full) + Sculpt.table(ctx.assets)
        meshes.forEach { m -> assertTrue("${m.tex} has no picture", m.tex in pics || m.tex in mats) }
        val dir = File("build/rooms957/${platform}_${count}_${style.name}").apply { mkdirs() }
        var n = 0
        fun pic(b: Bitmap): String { val f = "p${n++}.png"; File(dir, f).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }; return f }
        fun mesh(m: Mesh, skip: Set<Int> = emptySet()): String {
            val f = "m${n++}"; val ix = if (m.tex == GameRoomMesh.SHELF && skip.isNotEmpty()) m.index.filterIndexed { i, _ -> i / GameRoomMesh.INDEX !in skip }.toShortArray() else m.index
            File(dir, "$f.v").writeBytes(ByteArray(m.corners.capacity()).also { a -> m.corners.position(0); m.corners.get(a); m.corners.position(0) })
            File(dir, "$f.i").writeBytes(java.nio.ByteBuffer.allocate(ix.size * 2).order(java.nio.ByteOrder.LITTLE_ENDIAN).apply { asShortBuffer().put(ix) }.array())
            return """{"look":"${m.look}","tex":"${m.tex}","f":"$f"${at(m)}}"""
        }
        val q = { s: String -> org.json.JSONObject.quote(s) }
        // (A game in the hand is its own "room" here: the same pieces moved to where it is.)
        val rooms = ArrayList<String>(); val views = ArrayList<String>()
        fun room(ms: List<Mesh>, p: Map<String, Bitmap>, skip: Set<Int> = emptySet()) { rooms += "{\"meshes\":[${ms.joinToString { mesh(it, skip) }}],\"pics\":{${p.entries.joinToString { q(it.key) + ":\"" + pic(it.value) + "\"" }}}}" }
        fun view(name: String, aspect: Float, c: Camera, vararg r: Int) { views += """{"name":"$name","aspect":$aspect,"see":[${c.see.joinToString()}],"look":[${c.look.joinToString()}],"eye":[${c.x},${c.y},${c.z}],"rooms":[${r.joinToString()}],"me":null}""" }
        room(meshes, pics)
        view("enter", 1.778f, Camera(0f, 1.5f, 2.1f, 0f, -0.10f, 56f, 1.778f), 0); view("enter43", 1.333f, Camera(0f, 1.5f, 2.1f, 0f, -0.10f, 56f, 1.333f), 0)
        view("tv", 1.778f, Camera(0f, 1.12f, 0.05f, 0f, -0.30f, 50f, 1.778f), 0)
        view("console", 1.778f, Camera(0.12f, 0.92f, -0.50f, -0.16f, -0.60f, 46f, 1.778f), 0)
        view("left", 1.778f, Camera(1.0f, 1.5f, 0.9f, -1.05f, -0.10f, 56f, 1.778f), 0)
        val at = (plan.places.size * 0.3f).toInt()
        for ((name, i, o) in listOf(Triple("rest", at, 0f), Triple("half", at, 0.45f), Triple("out", at, 1f), Triple("right", plan.places.lastIndex, 1f))) {
            val e = plan.eye(i); val m = plan.pose(i, o); val id = rooms.size
            val held = GameRoomMesh.held(games[i]).map { h -> moved(h, m) }
            room(meshes, pics, setOf(i)); room(held, mapOf("front" to front(i), "spine" to side(i), "back" to side(i)))
            view(name, 1.778f, Camera(e[0], e[1], e[2], e[3], 0f, 56f, 1.778f), id, id + 1)
        }
        File(dir, "scene.json").writeText("""{"litV":${q(MuseumShaders.LIT_V)},"litF":${q(MuseumShaders.LIT_F)},"metalV":${q(MuseumShaders.METAL_V)},"metalF":${q(MuseumShaders.METAL_F)},"modelV":${q(MuseumShaders.MODEL_V)},"modelF":${q(MuseumShaders.MODEL_F)},
"fog":[${MuseumShaders.FOG_NEAR},${MuseumShaders.FOG_FAR}],"mist":[0.02,0.02,0.03],"mirror":0.0,"mats":{${mats.entries.joinToString { "\"${it.key}\":\"${pic(it.value)}\"" }}},"walker":[],"rooms":[${rooms.joinToString()}],"views":[${views.joinToString()}]}""")
        println("ROOM $platform $count: fronts=${plan.fronts} left=${plan.left} ${meshes.sumOf { it.index.size / 3 }} triangles, ${meshes.size} draws")
    }

    /** Every console on a table of its own, for the eye (VOLTCAP_ROOMS=CONSOLES). */
    private fun lineUp() {
        val assets = RuntimeEnvironment.getApplication().assets
        val all = org.json.JSONObject(File("src/main/assets/museum/consoles.json").readText()); val dir = File("build/rooms957/CONSOLES").apply { mkdirs() }
        var n = 0; val q = { s: String -> org.json.JSONObject.quote(s) }; val rooms = ArrayList<String>(); val views = ArrayList<String>()
        fun pic(b: Bitmap): String { val f = "p${n++}.png"; File(dir, f).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }; return f }
        val room = Room(0, RoomKind.ENTRANCE, "", Rect(-2.35f, -2.5f, 2.35f, 2.5f), 2.75f, emptyList(), emptyList(), null)
        val light = RoomLight(room, Rgb(0.24f, 0.23f, 0.23f), Rgb(0.44f, 0.40f, 0.36f), listOf(Spot(0f, 2.6f, 1.0f, 0f, 0.4f, 0f, Rgb(1f, 0.9f, 0.78f), 2.1f, 34f, 20f)))
        // (The sculpted ones twice: as they are, and the simple one before them, seen from several sides.)
        val only = System.getenv("VOLTCAP_SETS")?.split(',')
        for ((k, now) in (all.keys().asSequence().toList() + Sculpt.names(assets)).distinct().filter { only == null || it in only }.flatMap { k -> if (Sculpt.of(k, assets) != null) if (all.has(k)) listOf(k to true, k to false) else listOf(k to true) else listOf(k to false) }) {
            val sc = if (now) Sculpt.of(k, assets) else null; val c = all.optJSONObject(k)?.let { ConsoleModel.read(it, sculpt = sc) } ?: ConsoleModel.of(sc!!); val b = MeshBook()
            Shapes.slab(b.of(Look.SOLID, Sculpt.TABLE), -0.56f, 0.37f, -0.30f, 0.56f, 0.40f, 0.30f, 0.008f) { x, y, z, a, e, f -> light.at(x, y, z, a, e, f, Rgb(1f, 1f, 1f), true) }
            c.build(b, light, 0f, 0.40f, 0f, true)
            val ms = b.build().map { m -> val f = "m${n++}"; File(dir, "$f.v").writeBytes(ByteArray(m.corners.capacity()).also { a -> m.corners.position(0); m.corners.get(a); m.corners.position(0) })
                File(dir, "$f.i").writeBytes(java.nio.ByteBuffer.allocate(m.index.size * 2).order(java.nio.ByteOrder.LITTLE_ENDIAN).apply { asShortBuffer().put(m.index) }.array()); """{"look":"${m.look}","tex":"${m.tex}","f":"$f"${at(m)}}""" }
            println("CONSOLE $k ${b.build().sumOf { it.index.size / 3 }} triangles")
            val far = if (c.stand) 0.42f else 0.42f + maxOf(c.w, c.h) / 1000f * 0.9f; val name = if (now || Sculpt.of(k, assets) == null) k else "$k-before"
            fun view(n: String, turn: Float, up: Float, r: Float) { val cam = Camera(r * sin(turn) * cos(up), 0.40f + (sc?.h ?: (c.h / 1000f)) * 0.42f + r * sin(up), r * cos(turn) * cos(up), -turn, -up, 46f, 1.5f)
                views += """{"name":"$n","aspect":1.5,"see":[${cam.see.joinToString()}],"look":[${cam.look.joinToString()}],"eye":[${cam.x},${cam.y},${cam.z}],"rooms":[${rooms.size}],"me":null}""" }
            // (So far away that no corner of it is cut off.)
            fun fits(turn: Float, up: Float, r: Float): Boolean { val cam = Camera(r * sin(turn) * cos(up), 0.40f + sc!!.h * 0.42f + r * sin(up), r * cos(turn) * cos(up), -turn, -up, 46f, 1.5f)
                return listOf(-1f, 1f).all { x -> listOf(0f, 1f).all { y -> listOf(-1f, 1f).all { z -> cam.onScreen(x * sc.w / 2, 0.40f + y * sc.h, z * sc.d / 2)?.let { (u, v) -> kotlin.math.abs(u) < 0.95f && kotlin.math.abs(v) < 0.95f } ?: false } } } }
            val r = if (sc == null) far else generateSequence(0.16f) { it + 0.02f }.first { r -> fits(0.25f, 0.50f, r) && fits(2.7f, 0.5f, r) }; view(name, 0.25f, 0.50f, r)
            if (sc != null) { view("$k-left", -0.75f, 0.42f, r); view("$k-right", 0.95f, 0.38f, r); view("$k-back", 2.7f, 0.5f, r); view("$k-top", 0.05f, 1.2f, r); view("$k-near", 0.1f, 0.42f, r * 0.62f) }
            rooms += "{\"meshes\":[${ms.joinToString()}],\"pics\":{${sc?.pictures(2048)?.entries?.joinToString { q(it.key) + ":\"" + pic(it.value) + "\"" } ?: ""}}}"
        }
        val mats = MuseumPack.materials(MuseumStyle.WOOD, true) + Sculpt.table(assets)
        File(dir, "scene.json").writeText("""{"litV":${q(MuseumShaders.LIT_V)},"litF":${q(MuseumShaders.LIT_F)},"metalV":${q(MuseumShaders.METAL_V)},"metalF":${q(MuseumShaders.METAL_F)},"modelV":${q(MuseumShaders.MODEL_V)},"modelF":${q(MuseumShaders.MODEL_F)},
"fog":[${MuseumShaders.FOG_NEAR},${MuseumShaders.FOG_FAR}],"mist":[0.05,0.055,0.07],"mirror":0.0,"mats":{${mats.entries.joinToString { "\"${it.key}\":\"${pic(it.value)}\"" }}},"walker":[],"rooms":[${rooms.joinToString()}],"views":[${views.joinToString()}]}""")
    }

    /** Every piece of every console is closed and looks outwards: no side of it missing or inside out. */
    @Test fun consolesAreWhole() {
        val all = org.json.JSONObject(File("src/main/assets/museum/consoles.json").readText()); assertTrue(all.length() > 20)
        val room = Room(0, RoomKind.ENTRANCE, "", Rect(-2f, -2f, 2f, 2f), 2.7f, emptyList(), emptyList(), null); val light = RoomLight(room, Rgb(0.3f, 0.3f, 0.3f), Rgb(0.3f, 0.3f, 0.3f), emptyList())
        for (k in all.keys()) for (full in listOf(true, false)) {
            val b = MeshBook(); val o = all.getJSONObject(k); o.remove("pad"); val c = ConsoleModel.read(o); c.build(b, light, 0f, 0f, 0f, full)
            var volume = 0.0; var count = 0
            b.build().filter { it.look == Look.SOLID }.forEach { m -> for (t in m.index.indices step 3) {
                val p = (0..2).map { j -> val at = m.index[t + j].toInt() and 0xFFFF; FloatArray(3) { e -> m.corners.getFloat(at * Mesh.STRIDE + e * 4) } }
                volume += (p[0][0] * (p[1][1] * p[2][2] - p[1][2] * p[2][1]) - p[0][1] * (p[1][0] * p[2][2] - p[1][2] * p[2][0]) + p[0][2] * (p[1][0] * p[2][1] - p[1][1] * p[2][0])) / 6.0; count++ } }
            assertTrue("$k: turned inside out ($volume)", volume > 0.00005)
            assertTrue("$k: $count triangles", count in 300..(if (full) 16000 else 9000))
        }
    }

    private fun moved(m: Mesh, p: FloatArray): Mesh {
        val b = java.nio.ByteBuffer.allocateDirect(m.corners.capacity()).order(java.nio.ByteOrder.nativeOrder()); m.corners.position(0); b.put(m.corners); m.corners.position(0)
        for (i in 0 until m.count) { val o = i * Mesh.STRIDE; val x = b.getFloat(o); val y = b.getFloat(o + 4); val z = b.getFloat(o + 8); for (k in 0..2) b.putFloat(o + k * 4, p[k] * x + p[4 + k] * y + p[8 + k] * z + p[12 + k]) }
        b.position(0); return Mesh(m.look, m.tex, b, m.index)
    }

    @Test fun draw() {
        val what = System.getenv("VOLTCAP_ROOMS") ?: return
        what.split(',').forEach { w -> if (w == "CONSOLES") { lineUp(); return@forEach }; val (p, n) = (w.split(':') + "40"); write(p, n.toInt(), MuseumStyle.valueOf(w.split(':').getOrNull(2) ?: "MIDNIGHT")) }
    }

    /** Every game stands on a shelf inside its bookcase, in the order of the list, none in another one's place. */
    @Test fun everyGameHasItsPlace() {
        for (n in listOf(0, 1, 2, 5, 17, 40, 90, 200, 700, 3000)) for ((w, h, t) in listOf(Triple(135f, 190f, 15f), Triple(142f, 125f, 10f), Triple(190f, 135f, 28f), Triple(105f, 170f, 10f))) {
            val p = GameRoomPlan((0 until n).map { Boxed("$it", "$it", w, h, t, 0) })
            assertEquals("$n", n, p.places.size + p.left); if (n <= 200) assertEquals(0, p.left)
            val half = (if (p.fronts) w else t) / 2000f
            p.places.forEachIndexed { i, a ->
                assertTrue("$n/$i inside", a.along - half >= -GameRoomPlan.INNER / 2 - 0.01f && a.along + half <= GameRoomPlan.INNER / 2 + 0.01f)
                assertTrue("$n/$i under the ceiling", a.foot >= 0.2f && a.foot + h / 1000f < 2.3f)
                p.places.getOrNull(i + 1)?.let { b -> assertTrue("$n/$i reads on", b.wall > a.wall || b.wall == a.wall && (b.row > a.row || b.row == a.row && b.along - a.along >= half * 2 - 0.0001f)) }
            }
            // With the D-pad every game is reached: to the right through all of them, and up or down never leaves the bookcase.
            var i = 0; var c = 1; while (true) { i = p.step(i, 1, 0) ?: break; c++ }
            if (n > 0) assertEquals(p.places.size, c)
            p.places.indices.forEach { k -> for (d in listOf(-1, 1)) p.step(k, 0, d)?.let { o -> assertEquals(p.places[k].wall, p.places[o].wall); assertEquals(p.places[k].row + d, p.places[o].row) } }
        }
    }
}
