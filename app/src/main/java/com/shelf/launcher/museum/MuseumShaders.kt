package com.shelf.launcher.museum

/** 911: the drawing programs (OpenGL ES 2.0; the cloud pictures run the very same text in a browser's WebGL). */
object MuseumShaders {
    /** Pictures with the light baked into the corners. uMirror > 0: the floor, more see-through the flatter you look at it. */
    const val LIT_V = """
uniform mat4 uSee; uniform mat4 uPlace; uniform vec3 uEye; uniform vec2 uFog; uniform float uMirror;
attribute vec3 aAt; attribute vec2 aTex; attribute vec4 aTone;
varying vec2 vTex; varying vec4 vTone; varying float vFog;
void main() {
  vec4 at = uPlace * vec4(aAt, 1.0);
  vec3 to = uEye - at.xyz; float far = length(to);
  float flat1 = clamp(to.y / far * 1.7, 0.0, 1.0);
  vTone = vec4(aTone.rgb, aTone.a * (1.0 - uMirror * mix(1.0, 0.16, flat1)));
  vTex = aTex; float f = clamp((far - uFog.x) / (uFog.y - uFog.x), 0.0, 1.0); vFog = f * f;
  gl_Position = uSee * at;
}"""
    const val LIT_F = """
precision mediump float;
uniform sampler2D uTex; uniform vec3 uMist; uniform float uDim;
varying vec2 vTex; varying vec4 vTone; varying float vFog;
void main() {
  vec4 t = texture2D(uTex, vTex);
  // (Pictures come with their colour already times their alpha.)
  gl_FragColor = vec4(mix(t.rgb * vTone.rgb * 2.0, uMist * t.a, vFog) * uDim, t.a) * vTone.a;
}"""

    /** Shiny things: the direction is in the colour, the room's shine in a small picture. */
    const val METAL_V = """
uniform mat4 uSee; uniform mat4 uPlace; uniform mat4 uLook; uniform vec3 uEye; uniform vec2 uFog; uniform float uMirror;
attribute vec3 aAt; attribute vec2 aTex; attribute vec4 aTone;
varying vec2 vTex; varying float vTone; varying float vFog;
void main() {
  vec4 at = uPlace * vec4(aAt, 1.0);
  vec3 n = normalize((uLook * uPlace * vec4(aTone.rgb * 2.0 - 1.0, 0.0)).xyz);
  vTex = vec2(n.x * 0.48 + 0.5, 0.5 - n.y * 0.48); vTone = aTone.a * 2.0;
  float far = length(uEye - at.xyz); float f = clamp((far - uFog.x) / (uFog.y - uFog.x), 0.0, 1.0); vFog = f * f + uMirror * 0.0;
  gl_Position = uSee * at;
}"""
    const val METAL_F = """
precision mediump float;
uniform sampler2D uTex; uniform vec3 uMist; uniform float uDim;
varying vec2 vTex; varying float vTone; varying float vFog;
void main() { gl_FragColor = vec4(mix(texture2D(uTex, vTex).rgb * vTone, uMist, vFog) * uDim, 1.0); }"""

    /**
     * 958: a sculpted console. uTex: its colour with the light already in it (squared = how bright); uFine: what the surface does between the corners (two numbers)
     * and how shiny it is. Only the shine is worked out live: a big soft lamp, a strip of light and the room, seen in the surface.
     */
    const val MODEL_V = """
uniform mat4 uSee; uniform mat4 uPlace; uniform vec3 uEye; uniform vec2 uFog; uniform float uMirror;
attribute vec3 aAt; attribute vec2 aTex; attribute vec4 aTone;
varying vec2 vTex; varying vec3 vNor; varying vec3 vTo; varying float vFog;
void main() {
  vec4 at = uPlace * vec4(aAt, 1.0); vec3 to = uEye - at.xyz;
  vTex = aTex; vNor = (aTone.rgb * 255.0 - 128.0) / 127.0; vTo = to; float f = clamp((length(to) - uFog.x) / (uFog.y - uFog.x), 0.0, 1.0); vFog = f * f + uMirror * 0.0;
  gl_Position = uSee * at;
}"""
    const val MODEL_F = """
precision mediump float;
uniform sampler2D uTex; uniform sampler2D uFine; uniform mat3 uTurn; uniform vec3 uMist; uniform float uDim;
varying vec2 vTex; varying vec3 vNor; varying vec3 vTo; varying float vFog;
float lamp(vec3 r, vec3 k, vec3 u, vec3 w, vec2 half_, float soft) {
  float d = dot(r, k); vec2 p = abs(vec2(dot(r, u), dot(r, w))) / max(d, 0.02);
  vec2 q = smoothstep(half_ + soft, half_ - soft, p); return q.x * q.y * step(0.02, d);
}
void main() {
  vec3 a = texture2D(uTex, vTex).rgb; vec3 f = texture2D(uFine, vTex).rgb; float g = f.z;
  vec3 n0 = normalize(vNor); vec3 t = normalize(cross(vec3(0.3098, 0.9353, -0.1699), n0)); vec2 d = (f.xy - 0.50196) * 1.6; d -= clamp(d, -0.014, 0.014);
  vec3 n = normalize(uTurn * (n0 + t * d.x + cross(n0, t) * d.y)); vec3 v = normalize(vTo); float nv = clamp(dot(n, v), 0.03, 1.0); vec3 r = 2.0 * nv * n - v;
  float rough = 1.0 - g; float soft = 0.05 + rough * 1.1;
  vec3 e = mix(vec3(0.13, 0.085, 0.055), vec3(0.20, 0.18, 0.165), smoothstep(-0.20 - rough, 0.10 + rough, r.y));
  e += vec3(5.2, 4.9, 4.5) * lamp(r, vec3(-0.4700, 0.7800, 0.4130), vec3(0.6601, 0.0, 0.7512), vec3(0.5859, 0.6257, -0.5149), vec2(0.46, 0.34), soft);
  e += vec3(2.1, 2.3, 2.6) * lamp(r, vec3(0.8300, 0.3900, 0.3990), vec3(-0.4333, 0.0, 0.9012), vec3(0.3515, -0.9209, 0.1690), vec2(0.16, 0.60), soft);
  float f0 = mix(0.045, 0.60, smoothstep(0.935, 0.955, g)); float fr = f0 + (1.0 - f0) * pow(1.0 - nv, 5.0) * g;
  vec3 c = a * a + e * fr * g * g;
  gl_FragColor = vec4(mix(sqrt(c), uMist, vFog) * uDim, 1.0);
}"""

    const val FOG_NEAR = 9f
    const val FOG_FAR = 40f
}

/** Where the picture is taken from: plain matrices (column by column, as OpenGL wants them). */
class Camera(val x: Float, val y: Float, val z: Float, private val yaw: Float, pitch: Float, wide: Float, private val aspect: Float, aside: Float = 0f) {
    /** Turns the world so you look along -z. */
    val look = FloatArray(16)
    val see: FloatArray
    /** How far to the left and right (radians) anything on the screen can be. */
    private val reach: Float
    /** For [floor]: how much of the world half the screen's height shows, one metre away. */
    private val half: Float
    private val shift = aside

    init {
        val cy = kotlin.math.cos(yaw); val sy = kotlin.math.sin(yaw); val cp = kotlin.math.cos(pitch); val sp = kotlin.math.sin(pitch)
        // forward, right, up
        val fx = sy * cp; val fy = sp; val fz = -cy * cp
        val rx = cy; val rz = sy
        val ux = -sy * sp; val uy = cp; val uz = cy * sp
        look[0] = rx; look[4] = 0f; look[8] = rz; look[12] = -(rx * x + rz * z)
        look[1] = ux; look[5] = uy; look[9] = uz; look[13] = -(ux * x + uy * y + uz * z)
        look[2] = -fx; look[6] = -fy; look[10] = -fz; look[14] = fx * x + fy * y + fz * z
        look[15] = 1f
        // On a narrow screen (4:3) the same width of the room stays in view: it sees more up and down instead.
        half = kotlin.math.tan(wide / 2 * kotlin.math.PI.toFloat() / 180f).let { if (aspect < 1.6f) it * 1.6f / aspect.coerceAtLeast(0.6f) else it }.coerceAtMost(1.05f)
        val near = NEAR; val far = FAR
        val p = FloatArray(16)
        p[0] = 1f / (half * aspect); p[5] = 1f / half; p[10] = -(far + near) / (far - near); p[11] = -1f; p[14] = -2f * far * near / (far - near); p[8] = aside
        see = times(p, look)
        // (Looking up or down the corners of the screen reach further round.)
        val front = cp - half * kotlin.math.abs(sp)
        reach = if (front <= 0.05f) kotlin.math.PI.toFloat() else kotlin.math.atan2(half * aspect * (1f + kotlin.math.abs(aside)), front)
    }

    /** How much of the world the picture shows [far] metres away, and how far its middle is from straight ahead there (a card on the right: [aim]). */
    fun high(far: Float) = 2f * half * far
    fun broad(far: Float) = 2f * half * aspect * far
    fun aim(far: Float, axis: Int) = look[axis * 4] * shift * half * aspect * far

    /** Can you look through this door? What lies behind you, or round a corner, isn't drawn at all. */
    fun through(d: Door): Boolean {
        val w = MuseumPlan.DOOR_W / 2; val t = MuseumPlan.WALL
        if (kotlin.math.abs(d.along(x, z)) < w + 1.6f && d.into(x, z) in -1.6f..t + 1.6f) return true
        fun side(along: Float, into: Float) = d.at(along, into).let { (px, pz) -> MuseumWalk.wrap(kotlin.math.atan2(px - x, -(pz - z)) - yaw) }
        val mid = side(0f, t / 2)
        val wide = floatArrayOf(-w, w).maxOf { o -> maxOf(kotlin.math.abs(MuseumWalk.wrap(side(o, 0f) - mid)), kotlin.math.abs(MuseumWalk.wrap(side(o, t) - mid))) }
        return kotlin.math.abs(mid) - wide <= reach
    }

    /** The rooms in the picture: the one you are in, and up to two doors on, as far as you can see through them. */
    fun rooms(plan: MuseumPlan, here: Int): List<Int> {
        val out = arrayListOf(here); var edge = listOf(here)
        // (From behind Volt the eye may still be in the room before.)
        plan.roomAt(x, z)?.id?.let { if (it != here) { out += it; edge = listOf(here, it) } }
        repeat(2) {
            edge = edge.flatMap { r -> plan.doors.filter { (it.south == r || it.north == r) && through(it) }.map { if (it.south == r) it.north else it.south } }.filter { it !in out }.distinct()
            out += edge
        }
        return out
    }

    /** Where a point is on the screen: -1..1 to the right and up; null = behind you. */
    fun onScreen(px: Float, py: Float, pz: Float): Pair<Float, Float>? {
        fun row(r: Int) = see[r] * px + see[4 + r] * py + see[8 + r] * pz + see[12 + r]
        val w = row(3); if (w < 0.2f) return null
        return row(0) / w to row(1) / w
    }

    /** 917: the place on the floor under a finger ([u], [v] in -1..1, up is +); null = no floor there (the wall, the ceiling). */
    fun floor(u: Float, v: Float): Pair<Float, Float>? {
        val a = (u + shift) * half * aspect; val b = v * half
        fun way(i: Int) = -look[2 + i * 4] + look[i * 4] * a + look[1 + i * 4] * b
        val down = way(1); if (down > -0.03f) return null
        val t = y / -down
        return x + way(0) * t to z + way(2) * t
    }

    /** 958: is the table with your handheld under this finger? From in front of it only. */
    fun table(u: Float, v: Float): Boolean {
        val t = MuseumPlan.TABLE; if (z < t.z1) return false
        val a = onScreen(t.x0, 0.1f, t.z1) ?: return false; val b = onScreen(t.x1, MuseumPlan.TABLE_H + 0.3f, t.z1) ?: return false
        return u in a.first..b.first && v in a.second..b.second
    }

    /** The exhibit under a finger ([u], [v] in -1..1, up is +), in this room, nearest first. */
    fun pick(room: Room, u: Float, v: Float): Slot? = room.slots.filter { s ->
        // (Its front has to look this way: a picture on your own side of the wall isn't touched.)
        val c = onScreen(s.x, PICTURE_Y, s.z) ?: return@filter false
        if ((x - s.x) * s.nx + (z - s.z) * s.nz < 0.3f) return@filter false
        val top = onScreen(s.x, PICTURE_Y + 1.05f, s.z) ?: return@filter false
        val r = top.second - c.second
        kotlin.math.abs(v - c.second) < r && kotlin.math.abs(u - c.first) * aspect < r * 1.15f
    }.minByOrNull { (it.x - x) * (it.x - x) + (it.z - z) * (it.z - z) }

    companion object {
        /** The middle of the pictures on the walls. */
        const val PICTURE_Y = 1.7f
        const val WIDE = 56f
        /** Nearer than this nothing is drawn (you never stand closer to a wall). The larger, the finer the chip tells one depth from another. */
        const val NEAR = 0.12f
        const val FAR = 90f
        val NONE = floatArrayOf(1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f)
        /** Upside down through the floor: the room as the polished floor shows it. */
        val UNDER = floatArrayOf(1f, 0f, 0f, 0f, 0f, -1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f)

        fun times(a: FloatArray, b: FloatArray) = FloatArray(16) { i -> val c = i / 4; val r = i % 4; (0..3).fold(0f) { s, k -> s + a[k * 4 + r] * b[c * 4 + k] } }

        /** A figure standing at a place, looking the way it walks (its model looks along +z). */
        fun standing(x: Float, z: Float, heading: Float): FloatArray {
            // heading 0 = walking to -z: the model is turned half round.
            val a = heading + kotlin.math.PI.toFloat(); val c = kotlin.math.cos(a); val s = kotlin.math.sin(a)
            // Turning to the right (seen from above) by a: +z goes to (-sin a.., ) - see MuseumWalk's directions.
            return floatArrayOf(c, 0f, s, 0f, 0f, 1f, 0f, 0f, -s, 0f, c, 0f, x, 0f, z, 1f)
        }

        /** The eye for a walker: through their own eyes, or from behind and above Volt, never outside the walls. */
        fun of(w: MuseumWalk, aspect: Float): Camera {
            val b = w.behind
            if (b <= 0f) return Camera(w.x, MuseumWalk.EYE - w.low * MuseumWalk.BOW, w.z, w.yaw, w.pitch, WIDE, aspect, w.aside)
            val back = 3.1f * b
            var d = 0f
            val sx = -kotlin.math.sin(w.yaw); val sz = kotlin.math.cos(w.yaw)
            while (d < back && w.seesFrom(w.x + sx * (d + 0.1f), w.z + sz * (d + 0.1f))) d += 0.05f
            return Camera(w.x + sx * d, MuseumWalk.EYE + 0.62f * b, w.z + sz * d, w.yaw, w.pitch - 0.20f * b, WIDE, aspect, w.aside)
        }
    }
}
