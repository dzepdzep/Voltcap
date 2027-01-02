package com.shelf.launcher.museum

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * 911: the museum's rooms made for real (pieces, plaques, signs); with VOLTCAP_MUSEUM=1 they are written to app/build/museum911 for
 * tools/museum/shot.mjs, which draws them with the app's own shader text in a browser (CLOUD RENDER). Made-up games and covers.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class MuseumShot911RoboTest {
    private val names = listOf(
        "Star Garden" to "Game Boy Advance", "The Lantern Keeper's Very Long Journey Home" to "SNES/Super Famicom", "Ridge Runner 2" to "PlayStation", "Moss & Moon" to "Game Boy Color",
        "Paper Harbor" to "Nintendo DS", "Copper City" to "Genesis/Mega Drive", "Nightglass" to "Steam", "Tide Tactics" to "PlayStation 2", "Little Comet" to "NES/Famicom", "Hollow Orchard" to "Steam", "Kite Kingdom" to "Nintendo 64"
    )

    private fun cover(i: Int): Bitmap {
        val (w, h) = when (i % 4) { 0 -> 500 to 500; 1 -> 700 to 500; 2 -> 500 to 500; else -> 480 to 680 }
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(b); val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val hue = i * 47f % 360
        p.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), Color.HSVToColor(floatArrayOf(hue, 0.55f, 0.95f)), Color.HSVToColor(floatArrayOf((hue + 50) % 360, 0.75f, 0.35f)), Shader.TileMode.CLAMP); c.drawPaint(p); p.shader = null
        p.color = Color.argb(230, 255, 244, 214); c.drawCircle(w * 0.68f, h * 0.36f, w * 0.15f, p)
        repeat(4) { k -> p.color = Color.HSVToColor(floatArrayOf((hue + 60 + k * 12) % 360, 0.6f, 0.5f - k * 0.1f)); val y = h * (0.58f + k * 0.11f); c.drawPath(android.graphics.Path().apply { moveTo(0f, y + 40); for (x in 0..8) lineTo(w * x / 8f, y + 50 * kotlin.math.sin(x * 1.3f + k)); lineTo(w.toFloat(), h.toFloat()); lineTo(0f, h.toFloat()); close() }, p) }
        p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER; p.textSize = w * 0.12f; p.isFakeBoldText = true
        names[i % names.size].first.split(' ').take(3).forEachIndexed { k, t -> c.drawText(t.uppercase(), w / 2f, h * 0.16f + k * w * 0.12f, p) }
        return b
    }

    private fun shown(n: Int) = (0 until n).map { i -> val (t, c) = names[i % names.size]; Exhibit((if (c == "Steam") "steam:" else "ra:") + (i + 1), t, c, 1_766_000_000_000L - i * 41L * 86_400_000L, 30 + i * 3, 30 + i * 3, null, null) }

    /** 955: the wings, with Voltcap's own console pictures. */
    private fun wings(): List<Exhibit> {
        val g = names.mapIndexed { i, (t, c) -> com.shelf.launcher.data.Game(t, c, 1, com.shelf.launcher.data.SourceType.ROM, romPath = "/r/$i") }
        val time = g.withIndex().associate { (i, x) -> x.stableKey to (90 - i * 9) * 3_600_000L + 25 * 60_000L }
        val games = listOf("SNES", "GBA", "PS2", "NDS", "N64", "PSP").flatMapIndexed { i, p -> (0..(40 - i * 6)).map { com.shelf.launcher.data.Game("$p $it", p, 1, com.shelf.launcher.data.SourceType.ROM, romPath = "/$p/$it") } }
        val last = g.withIndex().associate { (i, x) -> x.stableKey to 1_766_000_000_000L - i * 9 * 86_400_000L }
        return MuseumContent.played(g, time, last) { it } +
            MuseumContent.finished(g.take(3), g.take(3).associate { it.stableKey to com.shelf.launcher.data.StatusEntry(com.shelf.launcher.data.PlayStatus.FINISHED, 1_766_000_000_000L) }, emptyMap(), emptyList(), { 0L }) { it } +
            MuseumContent.consoles(games, mapOf(games[0].stableKey to 31 * 3_600_000L)) { com.shelf.launcher.data.ConsoleNames.label(it) }
    }
    private val consoles: Map<String, Cover> get() = listOf("SNES", "GBA", "PS2", "NDS", "N64", "PSP").mapNotNull { p ->
        com.shelf.launcher.data.ConsoleArt.nameFor(p)?.let { f -> "console:$p" to Cover(android.graphics.BitmapFactory.decodeFile("src/main/assets/console_hw/$f.webp"), false) }
    }.toMap()

    @Test fun roomsAreWhole() {
        val n = System.getenv("VOLTCAP_MUSEUM_GAMES")?.toInt() ?: 11
        val ex = shown(n) + wings(); val plan = MuseumPlan.of(ex, Handheld.values().first { it.name == (System.getenv("VOLTCAP_HELD") ?: "THOR") })
        val out = System.getenv("VOLTCAP_MUSEUM")?.let { File("build/museum911").apply { mkdirs() } }
        val covers = ex.mapIndexed { i, e -> e.key to if (i % 7 == 4) Cover(Bitmap.createScaledBitmap(cover(i), 96, 96, true), true) else Cover(cover(i), false) }.toMap().filterKeys { it != "ra:4" } + consoles
        // 957 (owner, 2 Jan 2027: "instead of those basic trophies something more fitting"): the mastered game itself under the glass.
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val stands = ex.filter { it.kind == RoomKind.MASTERY }.associate { e ->
            e.key to com.shelf.launcher.ui.MuseumCases.standing(app, e, kotlinx.coroutines.runBlocking { com.shelf.launcher.ui.MuseumCases.side(app, null, e.title, com.shelf.launcher.ui.MuseumCases.platformOf(e.console) ?: e.console, true) })
        }
        assertTrue("every mastery has its case and its side", stands.values.all { it.case != null && it.spine != null })
        for (style in MuseumStyle.values()) for (full in listOf(true, false)) {
            if (out == null && (style != MuseumStyle.MIDNIGHT || full)) continue
            val packs = plan.rooms.map { MuseumPack.room(plan, it, style, full, true, "" to emptyList(), covers, stands, Sculpt.table(app.assets)[Sculpt.TABLE]) }
            val mats = MuseumPack.materials(style, full)
            packs.forEach { p -> p.meshes.forEach { m -> assertTrue("${m.tex} has no picture", m.tex in p.pictures || m.tex in mats) } }
            assertEquals(ex.size, packs.sumOf { p -> p.pictures.keys.count { it.startsWith("plaque:") } })
            // 956: the day on a gold plate in the frame, of every mastery and of every finished game whose day is known; nothing else has one.
            val dated = packs.flatMap { it.pictures.keys }.filter { it.startsWith("date:") }.toSet()
            assertEquals(ex.filter { it.kind == RoomKind.MASTERY || it.kind == RoomKind.FINISHED && it.at > 0 }.map { "date:${it.key}" }.toSet(), dated)
            assertEquals("each is in its frame", dated, packs.flatMap { it.meshes }.map { it.tex }.filter { it.startsWith("date:") }.toSet())
            // (The side of a case shows only where the case stands: a game with its cover.)
            assertEquals(ex.filter { it.kind == RoomKind.MASTERY && (covers[it.key]?.small != true || stands[it.key]?.console == null) }.map { "side:${it.key}" }.toSet(), packs.flatMap { it.meshes }.map { it.tex }.filter { it.startsWith("side:") }.toSet())
            if (out != null) write(File(out, "${style.name}_${if (full) "full" else "light"}").apply { mkdirs() }, plan, packs, mats, style, full)
        }
        // Nothing mastered: an honest empty hall.
        val none = MuseumPlan.of(emptyList())
        val empty = none.rooms.map { MuseumPack.room(none, it, MuseumStyle.MIDNIGHT, true, true, MuseumContent.nothing(true, true, Closest("Hollow Orchard", 41, 50)), emptyMap()) }
        if (out != null) write(File(out, "EMPTY_full").apply { mkdirs() }, none, empty, MuseumPack.materials(MuseumStyle.MIDNIGHT, true), MuseumStyle.MIDNIGHT, true)
    }

    private fun write(dir: File, plan: MuseumPlan, packs: List<RoomPack>, mats: Map<String, Bitmap>, style: MuseumStyle, full: Boolean) {
        var n = 0
        fun pic(b: Bitmap): String { val f = "p${n++}.png"; File(dir, f).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }; return f }
        fun mesh(m: Mesh): String {
            val f = "m${n++}"
            File(dir, "$f.v").writeBytes(ByteArray(m.corners.capacity()).also { a -> m.corners.position(0); m.corners.get(a); m.corners.position(0) })
            File(dir, "$f.i").writeBytes(java.nio.ByteBuffer.allocate(m.index.size * 2).order(java.nio.ByteOrder.LITTLE_ENDIAN).apply { asShortBuffer().put(m.index) }.array())
            return """{"look":"${m.look}","tex":"${m.tex}","f":"$f"${m.place?.let { ",\"place\":[${it.joinToString()}]" } ?: ""}}"""
        }
        val q = { s: String -> org.json.JSONObject.quote(s) }
        val views = StringBuilder(); val more = ArrayList<String>()
        fun view(name: String, aspect: Float, set: MuseumWalk.() -> Unit) {
            val w = MuseumWalk(plan); w.set()
            val c = Camera.of(w, aspect)
            val here = plan.roomAt(w.x, w.z)!!.id
            if (views.isNotEmpty()) views.append(",")
            views.append("""{"name":"$name","aspect":$aspect,"see":[${c.see.joinToString()}],"look":[${c.look.joinToString()}],"eye":[${c.x},${c.y},${c.z}],"rooms":[${c.rooms(plan, here).joinToString()}],"me":${if (w.behind > 0.45f) "[" + Camera.standing(w.x, w.z, w.heading).joinToString() + "]" else "null"}}""")
        }
        fun MuseumWalk.go(steps: Int) { repeat(steps) { step(1f / 60f) } }
        view("enter", 1.778f) { }
        view("enter43", 1.333f) { }
        // 958: your handheld on its table: from the door, before it, picked up half way, and its screen at the eyes.
        val assets = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>().assets; val look = System.getenv("VOLTCAP_COLOUR")?.toIntOrNull() ?: 0
        fun table(name: String, aspect: Float, way: Float, w: MuseumWalk) {
            val cam = Camera.of(w, aspect); val s = HandheldStand(); val p = Handhelds.read(plan.held!!.colours[look], assets, 1024, aspect) ?: return
            s.open = w.lowTo > 0f; repeat(90) { s.step(1f / 60f) }; s.taken = way > 0f; while (s.way < way) s.step(1f / 60f)
            val ms = p.model.near.mapIndexed { k, m -> mesh(Mesh(m.look, m.tex, m.corners, m.index, s.place(if (m.look == Look.SOLID) 0 else k, p.model, cam))) }
            val at = packs.size + more.size; more += "{\"meshes\":[${ms.joinToString()}],\"pics\":{${(p.pictures.entries.map { e -> e.key to e.value } + (HandheldModel.HOME to cover(1))).joinToString { q(it.first) + ":\"" + pic(it.second) + "\"" }}}}"
            views.append(""",{"name":"$name","aspect":$aspect,"see":[${cam.see.joinToString()}],"look":[${cam.look.joinToString()}],"eye":[${cam.x},${cam.y},${cam.z}],"rooms":[${(cam.rooms(plan, 0) + at).joinToString()}],"me":null}""")
        }
        if (full && dir.name != "EMPTY_full") {
            fun at(low: Float) = MuseumWalk(plan).apply { goTo(plan.table!!, true); lowTo = low; go(90) }
table("hands-door", 1.778f, 0f, MuseumWalk(plan)); table("hands", 1.778f, 0f, at(1f)); table("hands43", 1.333f, 0f, at(1f)); table("hands-half", 1.778f, 0.5f, at(1f)); table("hands-most", 1.778f, 0.85f, at(1f)); table("hands-there", 1.778f, 1f, at(1f))
        }
        view("back", 1.778f) { drag(2.9f, 0f); go(1) }
        view("left", 1.778f) { walkY = 1f; go(75); walkY = 0f; go(30); drag(-1.57f, 0f); go(1) }
        view("right", 1.778f) { walkY = 1f; go(75); walkY = 0f; go(30); drag(1.57f, 0f); go(1) }
        view("hall", 1.778f) { jump(1) }
        view("side", 1.778f) { jump(1); drag(0.8f, 0f); walkY = 1f; go(60) }
        plan.slots.firstOrNull()?.let { s -> view("at", 1.778f) { goTo(s, true) }; view("at43", 1.333f) { goTo(s, true) } }
        plan.slots.getOrNull(1)?.let { s -> view("card", 1.778f) { goTo(s, true); asideTo = 0.46f * 0.92f; go(90) }; view("card43", 1.333f) { goTo(s, true); asideTo = 0.6f * 0.92f; go(90) } }
        plan.slots.getOrNull(1)?.let { s -> view("at2", 1.778f) { goTo(s, true) } }
        plan.slots.getOrNull(4)?.let { s -> view("at5", 1.778f) { goTo(s, true); drag(0.5f, 0f); go(1) } }
        // (957: a step to the side and nearer, for what stands beside each of them.)
        plan.slots.filter { it.exhibit.kind == RoomKind.MASTERY }.take(8).forEachIndexed { i, t ->
            val c = Camera(t.sideX + t.nx * 1.0f - t.nz * 0.1f, 1.5f, t.sideZ + t.nz * 1.0f + t.nx * 0.1f, kotlin.math.atan2(-t.nx, t.nz) + 0.1f, -0.28f, 42f, 1f, 0f)
            views.append(""",{"name":"stand$i","aspect":1,"see":[${c.see.joinToString()}],"look":[${c.look.joinToString()}],"eye":[${c.x},${c.y},${c.z}],"rooms":[${t.room}],"me":null}""")
        }
        view("third", 1.778f) { jump(1); third = true; walkY = 0.8f; go(110) }
        view("end", 1.778f) { jump(plan.rooms.last { it.kind == RoomKind.MASTERY }.id); walkY = 1f; go(110) }
        // 955: the wings.
        RoomKind.values().drop(2).forEach { k ->
            val r = plan.rooms.firstOrNull { it.kind == k } ?: return@forEach
            val n = k.name.lowercase()
            view("$n-in", 1.778f) { jump(r.id) }
            view("$n-at", 1.778f) { goTo(r.slots[1], true) }
            view("$n-walk", 1.333f) { jump(r.id); third = true; walkY = 0.8f; go(110) }
            view("$n-end", 1.778f) { jump(plan.rooms.last { it.turn == r.turn }.id); walkY = 1f; go(70) }
        }
        File(dir, "scene.json").writeText("""{"litV":${q(MuseumShaders.LIT_V)},"litF":${q(MuseumShaders.LIT_F)},"metalV":${q(MuseumShaders.METAL_V)},"metalF":${q(MuseumShaders.METAL_F)},"modelV":${q(MuseumShaders.MODEL_V)},"modelF":${q(MuseumShaders.MODEL_F)},
"fog":[${MuseumShaders.FOG_NEAR},${MuseumShaders.FOG_FAR}],"mist":[${style.fog.r},${style.fog.g},${style.fog.b}],"mirror":${if (full) style.mirror else 0f},
"mats":{${mats.entries.joinToString { "\"${it.key}\":\"${pic(it.value)}\"" }}},"walker":[${MuseumPack.walker()[1].joinToString { mesh(it) }}],
"rooms":[${(packs.map { p -> "{\"meshes\":[${p.meshes.joinToString { mesh(it) }}],\"pics\":{${p.pictures.entries.joinToString { q(it.key) + ":\"" + pic(it.value) + "\"" }}}}" } + more).joinToString()}],"views":[$views]}""")
        println("MUSEUM ${dir.name}: " + packs.joinToString { p -> "room ${p.room}: ${p.meshes.sumOf { it.index.size / 3 }} triangles, ${p.meshes.size} draws, ${p.meshes.sumOf { it.corners.capacity() } / 1024} KB corners, ${p.pictures.values.sumOf { it.byteCount } / 1024} KB pictures" })
    }
}
