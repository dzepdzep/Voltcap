package com.shelf.launcher.museum

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.view.Choreographer
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentLinkedQueue
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLDisplay
import javax.microedition.khronos.opengles.GL10
import kotlin.math.sin

/** What the drawing thread tells the screen (always on the main thread). */
interface MuseumNews {
    /** [near]: right before it, its plaque can be read. */
    fun at(room: Int, facing: Slot?, near: Boolean)
    /** The first room is on the screen. */
    fun ready()
    /** The pictures are gone from the graphics chip (rare): load the rooms again. */
    fun lost()
    /** This handheld can't draw it: the list is shown instead. */
    fun broken(why: String)
    /** 958: the handheld you picked up is at your eyes: its screen is the whole picture. */
    fun picked() {}
}

/**
 * 911: draws the museum with OpenGL ES 2.0: only the rooms you can see from where you stand (up to two doors on), nothing while nothing moves.
 */
class MuseumRenderer(private val walk: MuseumWalk, @Volatile var style: MuseumStyle, private val full: Boolean, private val volt: Boolean, private val news: MuseumNews, /** 958: your handheld on its table. */ private val stand: HandheldStand? = null) : GLSurfaceView.Renderer {
    private class Piece(val look: Look, val tex: String, val corners: Int, val index: Int, val count: Int, val place: FloatArray? = null)
    private class Loaded(val pieces: List<Piece>, val pictures: Map<String, Int>)

    private val coming = ConcurrentLinkedQueue<Any>()
    private class Materials(val pics: Map<String, Bitmap>)
    private class Gone(val rooms: Set<Int>)

    private val main = android.os.Handler(android.os.Looper.getMainLooper())
    private val rooms = HashMap<Int, Loaded>()
    private var materials = mapOf<String, Int>()
    private class Held(val model: HandheldModel, val near: List<Piece>, val far: List<Piece>, val pictures: Map<String, Int>)
    private var held: Held? = null
    private class Home(val picture: Bitmap)
    private class Away
    private var home = 0
    private var pickedTold = false
    private var walker: List<List<Piece>> = emptyList()
    private var lit = 0; private var metal = 0; private var model = 0
    private var aspect = 1.78f
    private var last = 0L
    private var stride = 0f
    private var told: Triple<Int, Slot?, Boolean>? = null
    private var toldReady = false
    private var made = false
    /** The mirrored floor: off on Light, and turned off by itself when the pictures come too slowly. */
    @Volatile var mirror = full
    /** False once everything stands still (the view then stops asking for pictures). */
    @Volatile var moving = true; private set
    /** ms between pictures while moving, smoothed: the view reads it to lower the quality. */
    @Volatile var pace = 16f; private set
    /** Pictures drawn since it was opened: stands still while nothing moves. */
    @Volatile var drawn = 0L; private set

    fun materials(p: Map<String, Bitmap>) { coming += Materials(p) }
    fun room(p: RoomPack) { coming += p }
    fun drop(r: Set<Int>) { coming += Gone(r) }
    fun handheld(p: HandheldPack) { coming += p }
    /** The picture of Voltcap's home, for their screens. */
    fun home(b: Bitmap) { coming += Home(b) }
    /** Nobody is near the entrance hall: the handhelds' pictures go. */
    fun handheldAway() { coming += Away() }
    val waiting: Boolean get() = coming.isNotEmpty()

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        rooms.clear(); materials = emptyMap(); walker = emptyList(); told = null; held = null; home = 0
        try {
            lit = program(MuseumShaders.LIT_V, MuseumShaders.LIT_F); metal = program(MuseumShaders.METAL_V, MuseumShaders.METAL_F); model = program(MuseumShaders.MODEL_V, MuseumShaders.MODEL_F)
        } catch (t: Throwable) { main.post { news.broken(t.message ?: "shader") }; return }
        if (volt) walker = MuseumPack.walker().map { l -> l.map(::upload) }
        if (made) main.post { news.lost() }
        made = true
    }

    override fun onSurfaceChanged(gl: GL10?, w: Int, h: Int) { GLES20.glViewport(0, 0, w, h); aspect = w.toFloat() / h.coerceAtLeast(1) }

    override fun onDrawFrame(gl: GL10?) {
        // (A handheld that can't do it gets the list, never a closed app.)
        if (lit != 0) try { drawAll() } catch (t: Throwable) { lit = 0; moving = false; coming.clear(); main.post { news.broken(t.message ?: "draw") } } else coming.clear()
    }

    private fun drawAll() {
        drawn++
        val now = System.nanoTime()
        val gap = (now - last) / 1e9f
        val dt = if (last == 0L || gap > 0.25f) 1f / 60f else gap
        if (gap < 0.25f) pace += (gap * 1000f - pace) * 0.05f
        last = now
        // One room's worth of uploads per picture, so walking on never stumbles over it.
        val took = coming.poll()?.also(::take) != null
        val moved = walk.step(dt)
        val stirs = stand?.step(dt) == true
        moving = moved || took || stirs || coming.isNotEmpty()
        if (stand != null) { if (!stand.taken) pickedTold = false else if (stand.way >= 1f && !pickedTold) { pickedTold = true; main.post { news.picked() } } }
        val f = style.fog
        GLES20.glClearColor(f.r, f.g, f.b, 1f)
        GLES20.glDepthMask(true)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        val cam = Camera.of(walk, aspect)
        val here = walk.plan.roomAt(walk.x, walk.z)?.id ?: 0
        val shown = cam.rooms(walk.plan, here).mapNotNull { rooms[it] }
        if (shown.isNotEmpty() && materials.isNotEmpty()) {
            GLES20.glEnable(GLES20.GL_DEPTH_TEST); GLES20.glEnable(GLES20.GL_CULL_FACE); GLES20.glDisable(GLES20.GL_BLEND)
            stride += walk.speed * dt * 4.2f
            val swing = sin(stride) * (walk.speed / 1.2f).coerceAtMost(1f)
            val me = if (walk.behind > 0.45f && walker.isNotEmpty()) walker[((swing + 1f) * 2f + 0.5f).toInt().coerceIn(0, 4)] else null
            val myPlace = me?.let { Camera.standing(walk.x, walk.z, walk.heading) }
            if (mirror) {
                // The room upside down under the floor, then the floor over it.
                GLES20.glFrontFace(GLES20.GL_CW)
                shown.forEach { r -> r.pieces.forEach { p -> if (p.look <= Look.METAL) draw(p, r, cam, Camera.UNDER, 0f) } }
                if (me != null) me.forEach { draw(it, null, cam, Camera.times(Camera.UNDER, myPlace!!), 0f) }
                GLES20.glFrontFace(GLES20.GL_CCW)
                GLES20.glEnable(GLES20.GL_BLEND); GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA)
                shown.forEach { r -> r.pieces.forEach { p -> if (p.look == Look.FLOOR) draw(p, r, cam, Camera.NONE, style.mirror) } }
                GLES20.glDisable(GLES20.GL_BLEND)
            } else shown.forEach { r -> r.pieces.forEach { p -> if (p.look == Look.FLOOR) draw(p, r, cam, Camera.NONE, 0f) } }
            shown.forEach { r -> r.pieces.forEach { p -> if (p.look <= Look.METAL) draw(p, r, cam, Camera.NONE, 0f) } }
            me?.forEach { draw(it, null, cam, myPlace!!, 0f) }
            if (rooms[0].let { it != null && it in shown }) handheld(cam)
            GLES20.glEnable(GLES20.GL_BLEND); GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA); GLES20.glDepthMask(false)
            shown.forEach { r -> r.pieces.forEach { p -> if (p.look == Look.BLEND) draw(p, r, cam, Camera.NONE, 0f) } }
            GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE)
            shown.forEach { r -> r.pieces.forEach { p -> if (p.look == Look.GLOW) draw(p, r, cam, Camera.NONE, 0f) } }
            GLES20.glDepthMask(true)
            if (!toldReady && rooms.containsKey(here)) { toldReady = true; main.post { news.ready() } }
        }
        val t = walk.facing().let { Triple(here, it, walk.near(it)) }
        if (t != told) { told = t; main.post { news.at(t.first, t.second, t.third) } }
    }

    private fun take(m: Any) {
        when (m) {
            is Materials -> { GLES20.glDeleteTextures(materials.size, materials.values.toIntArray(), 0); materials = m.pics.mapValues { picture(it.value, it.key != "glass" && it.key != "voltface" && it.key != "shade") } }
            is RoomPack -> { free(rooms.remove(m.room)); rooms[m.room] = Loaded(m.meshes.map(::upload), m.pictures.mapValues { picture(it.value, false) }) }
            is HandheldPack -> { free(held); held = Held(m.model, m.model.near.map(::upload), m.model.far.map(::upload), m.pictures.mapValues { picture(it.value, false) }) }
            is Home -> { if (home != 0) GLES20.glDeleteTextures(1, intArrayOf(home), 0); home = picture(m.picture, false) }
            is Away -> { free(held); held = null }
            is Gone -> m.rooms.forEach { free(rooms.remove(it)) }
        }
    }

    private fun free(h: Held?) {
        if (h == null) return
        GLES20.glDeleteTextures(h.pictures.size, h.pictures.values.toIntArray(), 0)
        val b = (h.near + h.far).flatMap { listOf(it.corners, it.index) }.toIntArray(); GLES20.glDeleteBuffers(b.size, b, 0)
    }

    private fun handheld(cam: Camera) {
        val s = stand ?: return; val h = held ?: return
        val close = (full || s.open) && kotlin.math.hypot(cam.x, cam.z - MuseumPlan.TABLE_Z) < 2.6f
        (if (close) h.near else h.far).forEachIndexed { k, p ->
            // (The last one is the picture on its screen; it goes with the handheld itself.)
            val shown = p.look == Look.SOLID
            if (!shown || home != 0) draw(p, null, cam, s.place(if (shown) 0 else k, h.model, cam), 0f, h.pictures)
        }
    }

    private fun free(l: Loaded?) {
        if (l == null) return
        GLES20.glDeleteTextures(l.pictures.size, l.pictures.values.toIntArray(), 0)
        val b = l.pieces.flatMap { listOf(it.corners, it.index) }.toIntArray(); GLES20.glDeleteBuffers(b.size, b, 0)
    }

    private fun draw(p: Piece, room: Loaded?, cam: Camera, under: FloatArray, floor: Float, own: Map<String, Int>? = null) {
        val place = p.place?.let { Camera.times(under, it) } ?: under
        val tex = own?.get(p.tex) ?: room?.pictures?.get(p.tex) ?: materials[p.tex] ?: home.takeIf { it != 0 && p.tex == HandheldModel.HOME } ?: return
        val pr = when (p.look) { Look.METAL -> metal; Look.MODEL -> model; else -> lit }
        GLES20.glUseProgram(pr)
        fun at(n: String) = GLES20.glGetUniformLocation(pr, n).also { }
        val u = places.getOrPut(pr) { IntArray(NAMES.size) { at(NAMES[it]) } }
        GLES20.glUniformMatrix4fv(u[0], 1, false, cam.see, 0)
        GLES20.glUniformMatrix4fv(u[1], 1, false, place, 0)
        if (u[2] >= 0) GLES20.glUniformMatrix4fv(u[2], 1, false, cam.look, 0)
        GLES20.glUniform3f(u[3], cam.x, cam.y, cam.z)
        GLES20.glUniform2f(u[4], MuseumShaders.FOG_NEAR, MuseumShaders.FOG_FAR)
        GLES20.glUniform1f(u[5], floor)
        GLES20.glUniform3f(u[6], style.fog.r, style.fog.g, style.fog.b)
        GLES20.glUniform1f(u[7], 1f)
        GLES20.glUniform1i(u[8], 0)
        if (p.look == Look.MODEL) {
            GLES20.glUniform1i(u[9], 1); GLES20.glUniformMatrix3fv(u[10], 1, false, upright(place), 0)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE1); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, own?.get(p.tex + Mesh.FINE) ?: room?.pictures?.get(p.tex + Mesh.FINE) ?: return)
        }
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, p.corners); GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, p.index)
        for (i in 0..2) GLES20.glEnableVertexAttribArray(i)
        GLES20.glVertexAttribPointer(0, 3, GLES20.GL_FLOAT, false, Mesh.STRIDE, 0)
        GLES20.glVertexAttribPointer(1, 2, GLES20.GL_FLOAT, false, Mesh.STRIDE, 12)
        GLES20.glVertexAttribPointer(2, 4, GLES20.GL_UNSIGNED_BYTE, true, Mesh.STRIDE, 20)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, p.count, GLES20.GL_UNSIGNED_SHORT, 0)
    }

    private val places = HashMap<Int, IntArray>()

    private fun upload(m: Mesh): Piece {
        val ids = IntArray(2); GLES20.glGenBuffers(2, ids, 0)
        m.corners.position(0)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, ids[0]); GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, m.corners.capacity(), m.corners, GLES20.GL_STATIC_DRAW)
        val b = ByteBuffer.allocateDirect(m.index.size * 2).order(ByteOrder.nativeOrder()).asShortBuffer().put(m.index); b.position(0)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, ids[1]); GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, m.index.size * 2, b, GLES20.GL_STATIC_DRAW)
        return Piece(m.look, m.tex, ids[0], ids[1], m.index.size, m.place)
    }

    private fun picture(b: Bitmap, again: Boolean): Int {
        val id = IntArray(1); GLES20.glGenTextures(1, id, 0); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, id[0])
        val two = Integer.bitCount(b.width) == 1 && Integer.bitCount(b.height) == 1
        val wrap = if (again && two) GLES20.GL_REPEAT else GLES20.GL_CLAMP_TO_EDGE
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, wrap); GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, wrap)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, if (two) GLES20.GL_LINEAR_MIPMAP_LINEAR else GLES20.GL_LINEAR)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, b, 0)
        if (two) { GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D); if (sharp > 1f) GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, ANISO, sharp) }
        return id[0]
    }

    /** Pictures seen from the side stay sharp where the chip can do it. */
    private val sharp: Float by lazy {
        if (!full || GLES20.glGetString(GLES20.GL_EXTENSIONS)?.contains("texture_filter_anisotropic") != true) 1f
        else FloatArray(1).also { GLES20.glGetFloatv(0x84FF, it, 0) }[0].coerceIn(1f, 4f)
    }

    private fun program(v: String, f: String): Int {
        fun part(type: Int, text: String): Int {
            val s = GLES20.glCreateShader(type); GLES20.glShaderSource(s, text); GLES20.glCompileShader(s)
            val ok = IntArray(1); GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok, 0)
            check(ok[0] != 0) { GLES20.glGetShaderInfoLog(s) ?: "shader" }
            return s
        }
        val p = GLES20.glCreateProgram()
        GLES20.glAttachShader(p, part(GLES20.GL_VERTEX_SHADER, v)); GLES20.glAttachShader(p, part(GLES20.GL_FRAGMENT_SHADER, f))
        listOf("aAt", "aTex", "aTone").forEachIndexed { i, n -> GLES20.glBindAttribLocation(p, i, n) }
        GLES20.glLinkProgram(p)
        val ok = IntArray(1); GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, ok, 0)
        check(ok[0] != 0) { GLES20.glGetProgramInfoLog(p) ?: "program" }
        places.remove(p)
        return p
    }

    private companion object {
        const val ANISO = 0x84FE
        val NAMES = arrayOf("uSee", "uPlace", "uLook", "uEye", "uFog", "uMirror", "uMist", "uDim", "uTex", "uFine", "uTurn")

        /** How a place turns what stands there (its size taken out). */
        fun upright(m: FloatArray): FloatArray { val k = 1f / kotlin.math.sqrt(m[0] * m[0] + m[1] * m[1] + m[2] * m[2]); return FloatArray(9) { m[it / 3 * 4 + it % 3] * k } }
    }
}

/** 911: the museum's window on the screen. Asks for a picture only while something moves, at most 60 a second (30 on Light). */
@SuppressLint("ViewConstructor")
class MuseumSurface(context: Context, val renderer: MuseumRenderer, private val full: Boolean, private val auto: Boolean) : GLSurfaceView(context), Choreographer.FrameCallback {
    private var asked = 0L
    private var ticking = false
    private var slow = 0
    private var still = 0
    @Volatile private var running = false

    init {
        setEGLContextClientVersion(2)
        setEGLConfigChooser { egl, display -> wants(full).firstNotNullOfOrNull { (samples, depth) -> choose(egl, display, samples, depth) } ?: any(egl, display) ?: throw IllegalArgumentException("no config") }
        preserveEGLContextOnPause = true
        setRenderer(renderer)
        renderMode = RENDERMODE_WHEN_DIRTY
        // (The controller belongs to the museum's page, not to this picture.)
        isFocusable = false; isFocusableInTouchMode = false
    }

    private fun choose(egl: EGL10, display: EGLDisplay, samples: Int, depth: Int): EGLConfig? {
        val want = intArrayOf(EGL10.EGL_RED_SIZE, 8, EGL10.EGL_GREEN_SIZE, 8, EGL10.EGL_BLUE_SIZE, 8, EGL10.EGL_DEPTH_SIZE, depth, 0x3040, 4, EGL10.EGL_SAMPLE_BUFFERS, if (samples > 0) 1 else 0, EGL10.EGL_SAMPLES, samples, EGL10.EGL_NONE)
        val n = IntArray(1); val c = arrayOfNulls<EGLConfig>(1)
        return if (egl.eglChooseConfig(display, want, c, 1, n) && n[0] > 0) c[0] else null
    }

    /** Whatever this handheld has with a depth and OpenGL ES 2. */
    private fun any(egl: EGL10, display: EGLDisplay): EGLConfig? {
        val n = IntArray(1); val c = arrayOfNulls<EGLConfig>(1)
        return if (egl.eglChooseConfig(display, intArrayOf(EGL10.EGL_DEPTH_SIZE, 16, 0x3040, 4, EGL10.EGL_NONE), c, 1, n) && n[0] > 0) c[0] else null
    }

    /** Something changed (a stick, a room): draw until it is still again. */
    fun wake() { still = 0; tick() }

    private fun tick() { if (running && !ticking) { ticking = true; Choreographer.getInstance().postFrameCallback(this) } }

    override fun doFrame(now: Long) {
        ticking = false
        if (!running) return
        val every = every(display?.refreshRate ?: 60f, full)
        if (now - asked >= every) {
            asked = now; requestRender()
            // Automatic: too slow for two seconds: first without the mirror, then with fewer dots.
            if (auto && renderer.pace > (if (full) 23f else 43f)) { if (++slow == 120) renderer.mirror = false else if (slow == 260 && width > 0) holder.setFixedSize(width * 7 / 10, height * 7 / 10) } else if (slow in 1..119) slow--
        }
        // (The answer comes from the drawing thread a picture later: a few more before it rests.)
        if (renderer.moving || renderer.waiting) still = 0 else still++
        if (still < 8) tick()
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        if (!full && w > 0 && h > 0) holder.setFixedSize(w * 3 / 4, h * 3 / 4)
        wake()
    }

    companion object {
        /**
         * What to ask the graphics chip for, best first: smooth edges (samples) and how finely it tells near from far (depth bits).
         * 917 (D957, AYN Thor): asked for "16 at least" it gave 16, too coarse for a picture 5 mm before its mat: stripes from 3 m on.
         */
        fun wants(full: Boolean): List<Pair<Int, Int>> = listOf(if (full) 4 else 2, 0).flatMap { s -> listOf(s to 24, s to 16) }

        /** ns between two pictures, a whole number of the screen's own beats: 60 a second or a little more (90 on a 90 Hz screen, never 45), 30 on Light. */
        fun every(rate: Float, full: Boolean): Long {
            val r = if (rate in 20f..300f) rate else 60f
            val beats = ((r + 1f) / (if (full) 60f else 30f)).toInt().coerceAtLeast(1)
            return (beats * 1e9f / r - 2_000_000f).toLong()
        }
    }

    fun start() { running = true; onResume(); wake() }
    fun stop() { running = false; onPause() }
}
