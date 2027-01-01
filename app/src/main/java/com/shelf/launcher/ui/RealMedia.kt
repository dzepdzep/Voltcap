package com.shelf.launcher.ui

import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import coil.compose.AsyncImage

/*
 * The game as the real thing, from the user's template pack (MediaTemplates.kt): the console's own empty
 * cartridge / card / UMD with the game's label scan behind its window (or, without a scan, the cartridge that
 * has the system's label frame printed on it, with the cover in the frame's art window), discs with the art on
 * the printable ring under the disc's own print, and 3D boxes: the box art (or the cover inside the system's
 * printed border) and the system's spine, put in perspective under the glass overlay, turning slightly.
 */

/** A disc's printable ring (between the hub and the rim). */
private class DiscRing(private val inner: Float, private val outer: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val c = Offset(size.width / 2, size.height / 2)
        val r = minOf(size.width, size.height) / 2
        return Outline.Generic(Path().apply {
            fillType = PathFillType.EvenOdd
            addOval(Rect(c, r * outer))
            addOval(Rect(c, r * inner))
        })
    }
}

/** Update 284: where a tall cover is cut on the plain cartridge — its upper part kept (as on your pack's shells, 0.3 down). */
internal val PLAIN_CART_CROP = androidx.compose.ui.BiasAlignment(0f, -0.4f)

/**
 * Cartridge or disc from the template pack, fitted inside [modifier] with its own proportions. [labelScan] is the
 * game's real label (ScreenScraper's scan), [cover] its cover: with a scan the plain shell is used, with only the
 * cover the shell with the system's label frame. Returns false when the pack has nothing for this console.
 */
@Composable
internal fun TemplateMedia(tpl: MediaTpl, labelScan: Any?, cover: Any?, modifier: Modifier = Modifier, smallDisc: Boolean = false): Boolean {
    val disc = tpl.disc
    // Update 169: never the label versions (tpl_cartl_*): they carry each system's printed brand art (the 3DS / Switch
    // headers, SEGA / GENESIS bars, ratings, seals). The cover goes into the plain shell's window, which has the console's
    // logo where its moulded brand was (res tpl_cart_*, cleaned).
    val useLabelFrame = false
    // (Update 297, Toni: the Switch card's sticker: without a real label scan, a Switch card wears its label frame — the
    // template pack's horizontal red NINTENDO SWITCH header across the top of the sticker, as every real Switch game card
    // has (SwitchLabel) — and the cover is cut into the art window under it. A real label scan is the whole sticker and
    // keeps the plain shell, as before.)
    val switchFrame = SwitchLabel.useFrame(tpl, labelScan != null)
    val cart = if (useLabelFrame || switchFrame) tpl.label else tpl.cart
    if (disc == null && cart == null) return false
    val art = labelScan ?: cover
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        if (disc != null) {
            val side = minOf(maxWidth, maxHeight) * (if (smallDisc) 0.7f else 1f)
            Box(Modifier.size(side, side)) {
                // Discs are printed paper-white where the art is thin; the art fills the printable ring.
                Box(Modifier.fillMaxSize().clip(DiscRing(MediaTemplates.RING_INNER, MediaTemplates.RING_OUTER)).background(Color(0xFFE9E6DF))) {
                    if (art != null) AsyncImage(mediaArtModel(art), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) // (Update 157)
                }
                Image(com.shelf.launcher.ui.cachedPainterResource(disc), null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
            }
        } else if (cart != null) {
            val w = minOf(maxWidth, maxHeight * cart.aspect)
            val h = w / cart.aspect
            val win = cart.win
            val mask = com.shelf.launcher.ui.cachedImageResource(cart.mask)
            Box(Modifier.size(w, h)) {
                Box(
                    Modifier
                        .offset(x = w * win[0], y = h * win[1])
                        .size(w * (win[2] - win[0]), h * (win[3] - win[1]))
                        // Only inside the shell's window (round for a UMD, notched for others): the mask cuts it.
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            val mw = mask.width.toFloat(); val mh = mask.height.toFloat()
                            drawImage(
                                mask,
                                srcOffset = IntOffset((win[0] * mw).toInt(), (win[1] * mh).toInt()),
                                srcSize = IntSize(((win[2] - win[0]) * mw).toInt().coerceAtLeast(1), ((win[3] - win[1]) * mh).toInt().coerceAtLeast(1)),
                                dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                                blendMode = BlendMode.DstIn
                            )
                        }
                        .background(Color(0xFFE9E6DF))
                ) {
                    // (Update 206: stretched to fill the label window exactly — the art adapts to the label, never cut.)
                    // (Update 215: a cover at its own shape, fitted in the window, never stretched; a label scan still fills it.)
                    // (Update 260: a UMD's window is round — its cover cut square round its middle fills it, as a disc's
                    // label does; fitted, a tall cover left grey bands either side.)
                    val roundWindow = cart.res == com.shelf.launcher.R.drawable.tpl_cart_psp || cart.res == com.shelf.launcher.R.drawable.tpl_cartl_psp
                    // (Update 284, Toni: "fill the window but don't stretch the picture": on Voltcap's plain cartridge — the one
                    // disc games get — a tall cover fills the near-square window, cut to it (its upper part kept, where the
                    // title usually is) instead of standing in the middle with paper either side. Never stretched.)
                    val fillCover = cart.res == com.shelf.launcher.R.drawable.tpl_cart_generic
                    if (art != null) AsyncImage(
                        mediaArtModel(art), null,
                        contentScale = if (labelScan != null) ContentScale.FillBounds else if (roundWindow || fillCover || switchFrame) ContentScale.Crop else ContentScale.Fit,
                        alignment = if (switchFrame) SwitchLabel.CROP else if (fillCover && labelScan == null) PLAIN_CART_CROP else Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) // (Update 157)
                }
                Image(com.shelf.launcher.ui.cachedPainterResource(cart.res), null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
            }
        }
    }
    return true
}

/**
 * Update 317 (Perfetto, Flip 2: the drawn console cartridges turned from a picture taken of the screen — ~10 ms of the
 * screen's drawing each, ~34 ms a frame while new games came in): [TemplateMedia]'s cartridge front made as one picture
 * away from the screen's thread — the window in the paper colour, the art in it as TemplateMedia lays it (stretched for
 * a label scan, cut to it for the round / plain / Switch windows, else fitted), cut by the shell's mask, the shell over
 * it — so the turned piece is drawn from it (solidPiece's faceArt) like the drawn shells. Null for a disc, or while the
 * art loads.
 */
@Composable
internal fun rememberTemplateCartFront(tpl: MediaTpl, labelScan: Any?, cover: Any?): PieceFace? {
    if (tpl.disc != null) return null
    val switchFrame = SwitchLabel.useFrame(tpl, labelScan != null)
    val cart = (if (switchFrame) tpl.label else tpl.cart) ?: return null
    val art = labelScan ?: cover
    val bmp = rememberSoftBitmap(art, 480)
    val ctx = LocalContext.current.applicationContext
    // (As TemplateMedia picks them.)
    val roundWindow = cart.res == com.shelf.launcher.R.drawable.tpl_cart_psp || cart.res == com.shelf.launcher.R.drawable.tpl_cartl_psp
    val fillCover = cart.res == com.shelf.launcher.R.drawable.tpl_cart_generic
    val stretch = labelScan != null
    val crop = !stretch && (roundWindow || fillCover || switchFrame)
    val align = (if (switchFrame) SwitchLabel.CROP else if (fillCover && labelScan == null) PLAIN_CART_CROP else Alignment.Center) as? androidx.compose.ui.BiasAlignment
    val hb = align?.horizontalBias ?: 0f
    val vb = align?.verticalBias ?: 0f
    val ready = art == null || bmp != null
    val key = "tplfront|${cart.res}|${cart.mask}|${bmp?.let { System.identityHashCode(it) } ?: "none"}|$stretch|$crop|$hb|$vb"
    val known = remember(key) { if (ready) DerivedArt.peekNamed<android.graphics.Bitmap>(key) else null }
    val made = remember(key) { androidx.compose.runtime.mutableStateOf<android.graphics.Bitmap?>(null) }
    androidx.compose.runtime.LaunchedEffect(key) {
        if (!ready || known != null) return@LaunchedEffect
        made.value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching { templateCartFront(ctx, cart, bmp, stretch, crop, hb, vb)?.let { b -> DerivedArt.named(key) { b } } }.getOrNull()
        }
    }
    val front = known ?: made.value
    return remember(front, cart) { front?.let { PieceFace(it.asImageBitmap(), cart.aspect) } }
}

/** Update 317: see [rememberTemplateCartFront]. Up to [maxSide] px on its longer side; null when a picture can't be read. */
internal fun templateCartFront(
    ctx: android.content.Context, cart: CartTpl, label: android.graphics.Bitmap?, stretch: Boolean, crop: Boolean,
    hBias: Float, vBias: Float, maxSide: Int = 640
): android.graphics.Bitmap? {
    val shell = DerivedArt.named("tplres|${cart.res}") { android.graphics.BitmapFactory.decodeResource(ctx.resources, cart.res) ?: EMPTY_BITMAP }
        .takeIf { it !== EMPTY_BITMAP } ?: return null
    val mask = DerivedArt.named("tplres|${cart.mask}") { android.graphics.BitmapFactory.decodeResource(ctx.resources, cart.mask) ?: EMPTY_BITMAP }
        .takeIf { it !== EMPTY_BITMAP } ?: return null
    val a = cart.aspect.coerceAtLeast(0.05f)
    val w = if (a >= 1f) maxSide else (maxSide * a).toInt().coerceAtLeast(1)
    val h = (w / a).toInt().coerceAtLeast(1)
    val out = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
    val c = android.graphics.Canvas(out)
    val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG or android.graphics.Paint.ANTI_ALIAS_FLAG)
    val win = cart.win
    val wl = w * win[0]; val wt = h * win[1]
    val ww = (w * (win[2] - win[0])).toInt().coerceAtLeast(1)
    val wh = (h * (win[3] - win[1])).toInt().coerceAtLeast(1)
    // The window: paper, the art laid in it, cut by the mask.
    val pane = android.graphics.Bitmap.createBitmap(ww, wh, android.graphics.Bitmap.Config.ARGB_8888)
    val pc = android.graphics.Canvas(pane)
    pc.drawColor(0xFFE9E6DF.toInt())
    if (label != null && label.width > 0 && label.height > 0) {
        val lw = label.width.toFloat(); val lh = label.height.toFloat()
        val dst = if (stretch) android.graphics.RectF(0f, 0f, ww.toFloat(), wh.toFloat()) else {
            val k = if (crop) maxOf(ww / lw, wh / lh) else minOf(ww / lw, wh / lh)
            val dw = lw * k; val dh = lh * k
            val x = (ww - dw) * (1f + hBias) / 2f
            val y = (wh - dh) * (1f + vBias) / 2f
            android.graphics.RectF(x, y, x + dw, y + dh)
        }
        pc.drawBitmap(label, null, dst, paint)
    }
    val mw = mask.width.toFloat(); val mh = mask.height.toFloat()
    val src = android.graphics.Rect(
        (win[0] * mw).toInt(), (win[1] * mh).toInt(),
        (win[0] * mw).toInt() + ((win[2] - win[0]) * mw).toInt().coerceAtLeast(1),
        (win[1] * mh).toInt() + ((win[3] - win[1]) * mh).toInt().coerceAtLeast(1)
    )
    val cut = android.graphics.Paint(paint).apply { xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN) }
    pc.drawBitmap(mask, src, android.graphics.Rect(0, 0, ww, wh), cut)
    c.drawBitmap(pane, wl, wt, paint)
    pane.recycle()
    c.drawBitmap(shell, null, android.graphics.Rect(0, 0, w, h), paint)
    // (Kept on the GPU, as the sides' picture is — sideArtOf.)
    return if (android.os.Build.VERSION.SDK_INT >= 26) out.copy(android.graphics.Bitmap.Config.HARDWARE, false) ?: out else out
}

private val EMPTY_BITMAP: android.graphics.Bitmap by lazy { android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ALPHA_8) }

/**
 * A game picture as a plain (software) bitmap the perspective drawing can use; null while it loads. Update 202: [trim]
 * for a cover (or box front scan) drawn on a case: flat strips that are part of its file trimmed off (TrimMargins.kt),
 * under its own memory key. Off for spines, backs, discs, cartridge labels and the 3D models.
 */
@Composable
internal fun rememberSoftBitmap(model: Any?, maxSide: Int = 720, trim: Boolean = false): android.graphics.Bitmap? {
    val context = LocalContext.current
    // (Update 147: a picture already in memory is there from the first frame — a case or piece coming back on screen
    // used to go blank for a moment while it was looked up again.)
    val key = remember(model, maxSide, trim) { (model as? String)?.let { coil.memory.MemoryCache.Key(softKey(maxSide, it, trim)) } }
    val cached = remember(key) { key?.let { coil.Coil.imageLoader(context).memoryCache?.get(it)?.bitmap } }
        ?.also { b -> (model as? String)?.let { Models3D.noteSource(b, it) } }
        // (Update 208: a flat-colour stand-in is no picture.)
        ?.takeUnless { FlatArt.isKnown(model) }
    // QA (V4): the value is tagged with the picture it belongs to — produceState keeps its last value when [model] changes,
    // so for the first frame(s) after a slot moved on to another game it returned the LAST game's cover (a case or
    // cartridge wearing the previous game's picture for a moment).
    val tag = model to trim
    val st by produceState<Pair<Any?, android.graphics.Bitmap?>>(tag to cached, model, trim) {
        if (model == null) { value = tag to null; return@produceState }
        if (cached != null) { value = tag to cached; if (PerfDiag.on) PerfDiag.softHits++; return@produceState }
        if (PerfDiag.on) PerfDiag.softMisses++
        value = tag to null
        value = tag to kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            softPicture(context, model, maxSide, trim)
        }
    }
    return cached ?: st.second.takeIf { st.first == tag || QaFault.on("stale_soft") }
}

/** [rememberSoftBitmap]'s reading (886: by itself, for what is made ahead): the picture in memory, else read; null when it cannot be. Away from the screen's thread. */
internal suspend fun softPicture(context: android.content.Context, model: Any, maxSide: Int, trim: Boolean): android.graphics.Bitmap? {
    if (model is String) coil.Coil.imageLoader(context).memoryCache?.get(coil.memory.MemoryCache.Key(softKey(maxSide, model, trim)))?.bitmap?.takeUnless { FlatArt.isKnown(model) }?.let { return it }
    return runCatching {
        // (Update 147: always a still picture — an animated cover came back as an animated drawable, not a bitmap,
        // and the 3D pieces and cases stayed a plain grey card.)
        val req = coil.request.ImageRequest.Builder(context).data(model).size(maxSide, maxSide)
            .precision(coil.size.Precision.INEXACT).allowHardware(false)
            .setParameter(com.shelf.launcher.data.AnimatedArt.PARAM_STILL, true)
            .apply { if (trim) transformations(TrimUniformMargins) }
            .apply { if (model is String) memoryCacheKey(coil.memory.MemoryCache.Key(softKey(maxSide, model, trim))) }.build()
        drawableBitmap((coil.Coil.imageLoader(context).execute(req).also { r -> noteFailed(model, r) } as? coil.request.SuccessResult)?.drawable, maxSide)
            // (Update 151: remembered as this address's picture, so the 3D pieces made with it are found again.)
            ?.also { b -> (model as? String)?.let { Models3D.noteSource(b, it) } }
            // (Update 208: a flat-colour stand-in is no picture.)
            ?.takeUnless { b -> FlatArt.check(model, b) }
            // (Update 232, #60: its upload to the GPU started here, off the screen's thread, not in its first frame.)
            ?.also { b -> prepareSoft(b) }
    }.getOrNull()
}

/**
 * Update 208: pictures that are one flat colour — ScreenScraper sometimes serves a pure green 395 × 680 stand-in instead
 * of a missing scan (the green back of the Ben 10 PSP cases; 14 such files were saved on the Thor). They count as no
 * picture: the next one in line (the back cut from the full box scan, a printed back, the cover, Voltcap's spine) shows.
 * Found when decoded; [version] makes the pieces that asked look again.
 */
internal object FlatArt {
    private val known = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    val version = readableByAll { androidx.compose.runtime.mutableIntStateOf(0) }

    fun isKnown(model: Any?): Boolean = (model as? String)?.let { it in known } == true

    /** Notes [model] as a stand-in when [b] is one flat colour; true then. */
    fun check(model: Any?, b: android.graphics.Bitmap?): Boolean {
        if (b == null || model !is String || !flat(b)) return false
        if (known.add(model)) android.os.Handler(android.os.Looper.getMainLooper()).post { version.intValue++ }
        return true
    }

    /**
     * Every pixel of a 32 × 32 filtered copy within a few levels of the middle one (a picture of anything has some variation).
     * Update 514: it was 7 × 7 single pixels of the picture itself — a cover of one colour with thin lines or small writing (a
     * plain sleeve with its logo; the QA fixture's numbered cards) fell between them, counted as a stand-in, and its 3D case
     * showed a blank front (Retroid Nova, 16:9 art). The filtered copy averages every part of the picture in; a real one-colour
     * stand-in is still one colour.
     */
    fun flat(b: android.graphics.Bitmap): Boolean = runCatching {
        if (b.width < 8 || b.height < 8) return false
        val soft = if (b.isHardwareBitmap()) b.copy(android.graphics.Bitmap.Config.ARGB_8888, false) else b
        val small = android.graphics.Bitmap.createScaledBitmap(soft, FLAT_GRID, FLAT_GRID, true)
        val px = IntArray(FLAT_GRID * FLAT_GRID)
        small.getPixels(px, 0, FLAT_GRID, 0, 0, FLAT_GRID, FLAT_GRID)
        if (small !== soft) small.recycle()
        flatPixels(px)
    }.getOrDefault(false)

    private const val FLAT_GRID = 32

    /** (Update 514, pure for the unit test:) every pixel within 6 levels of the middle one, alpha included. */
    internal fun flatPixels(px: IntArray): Boolean {
        if (px.isEmpty()) return false
        val first = px[px.size / 2]
        for (p in px) for (sh in intArrayOf(0, 8, 16, 24)) if (kotlin.math.abs(((p shr sh) and 255) - ((first shr sh) and 255)) > 6) return false
        return true
    }
}

/** Update 208: [this] without the pictures found to be flat-colour stand-ins ([FlatArt]); the same list when there are none. */
internal fun List<Pair<String, String>>?.withoutFlat(): List<Pair<String, String>>? =
    if (this == null || none { FlatArt.isKnown(it.second) }) this else filterNot { FlatArt.isKnown(it.second) }

/** Update 205: a picture being loaded by [rememberSoftLoad]: the bitmap (null while loading or when it failed) and whether the load is over. */
internal class SoftLoad(val bitmap: android.graphics.Bitmap?, val done: Boolean)

/**
 * Update 205: [rememberSoftBitmap] that also says when it has finished — so a real spine still on its way shows a neutral
 * stand-in instead of Voltcap's own spine popping to the real one, and one that can't load falls back to Voltcap's.
 */
/** 884 (D868): a picture that could not be read is remembered, as the flat covers do ([StyleArtFailed]); one there was no memory for is not. */
private fun noteFailed(model: Any?, r: coil.request.ImageResult) {
    if (model is String && r is coil.request.ErrorResult && r.throwable !is OutOfMemoryError) StyleArtFailed.note(model)
}

@Composable
internal fun rememberSoftLoad(model: Any?, maxSide: Int = 720, trim: Boolean = false): SoftLoad {
    val context = LocalContext.current
    val key = remember(model, maxSide, trim) { (model as? String)?.let { coil.memory.MemoryCache.Key(softKey(maxSide, it, trim)) } }
    val cached = remember(key) { key?.let { coil.Coil.imageLoader(context).memoryCache?.get(it)?.bitmap } }
        ?.takeUnless { FlatArt.isKnown(model) }
    val start = remember(model, cached) { SoftLoad(cached, model == null || cached != null) }
    // QA (V4): tagged with its model, as rememberSoftBitmap — the previous game's spine showed for a frame.
    val st by produceState<Pair<Any?, SoftLoad>>(model to start, model) {
        val tag = model
        if (model == null || cached != null) { value = tag to start; return@produceState }
        value = tag to SoftLoad(null, false)
        val b = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                val req = coil.request.ImageRequest.Builder(context).data(model).size(maxSide, maxSide)
                    .precision(coil.size.Precision.INEXACT).allowHardware(false)
                    .setParameter(com.shelf.launcher.data.AnimatedArt.PARAM_STILL, true)
                    .apply { if (trim) transformations(TrimUniformMargins) }
                    .apply { if (key != null) memoryCacheKey(key) }.build()
                drawableBitmap((coil.Coil.imageLoader(context).execute(req).also { r -> noteFailed(model, r) } as? coil.request.SuccessResult)?.drawable, maxSide)
                    ?.also { bmp -> (model as? String)?.let { Models3D.noteSource(bmp, it) } }
                    ?.takeUnless { bmp -> FlatArt.check(model, bmp) }
                    // (Update 232, #60: its upload to the GPU started here, off the screen's thread, not in its first frame.)
                    ?.also { bmp -> prepareSoft(bmp) }
            }.getOrNull()
        }
        value = tag to SoftLoad(b, true)
    }
    return if (cached != null || st.first != model) start else st.second
}

/**
 * Update 166: decodes [urls] ahead as the plain bitmaps [rememberSoftBitmap] reads (same size, same memory key), so a 3D
 * case or 3D piece sliding into a carousel has its cover at once — the carousel warmed only the flat covers, and the 3D
 * ones came in dark for a moment while scrolling.
 */
internal fun warmSoft(context: android.content.Context, urls: List<String>, maxSide: Int, trim: Boolean = false, prepare: Boolean = true) {
    val loader = coil.Coil.imageLoader(context)
    for (u in urls) {
        val flight = softKey(maxSide, u, trim)
        val key = coil.memory.MemoryCache.Key(flight)
        if (loader.memoryCache?.get(key) != null) continue
        // (Update 232, #60: a picture still decoding from the step before isn't asked for again — each step re-sent the
        // ones not in memory yet.)
        if (!softInFlight.add(flight)) continue
        try { loader.enqueue(
            coil.request.ImageRequest.Builder(context).data(u).size(maxSide, maxSide)
                .precision(coil.size.Precision.INEXACT).allowHardware(false)
                .setParameter(com.shelf.launcher.data.AnimatedArt.PARAM_STILL, true)
                // (Update 202: as rememberSoftBitmap with trim — same transformation, same key.)
                .apply { if (trim) transformations(TrimUniformMargins) }
                .memoryCacheKey(key)
                .listener(object : coil.request.ImageRequest.Listener {
                    override fun onSuccess(request: coil.request.ImageRequest, result: coil.request.SuccessResult) {
                        softInFlight.remove(flight)
                        // (Update 232, #60: its GPU upload started now, not in the first frame that draws it.)
                        if (prepare) prepareSoft((result.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap)
                    }
                    override fun onError(request: coil.request.ImageRequest, result: coil.request.ErrorResult) { softInFlight.remove(flight) }
                    override fun onCancel(request: coil.request.ImageRequest) { softInFlight.remove(flight) }
                })
                .build()
        ) } catch (t: Throwable) { softInFlight.remove(flight); throw t }
    }
}

/** (Update 232, #60: the [warmSoft] memory keys being decoded now, so one isn't queued twice.) */
private val softInFlight = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

/**
 * (Update 232, #60: a plain bitmap's upload to the GPU started ahead (asynchronous from Android 7), so the 3D case drawing
 * it first doesn't wait for it in that frame.)
 */
internal fun prepareSoft(b: android.graphics.Bitmap?) {
    if (b == null || android.os.Build.VERSION.SDK_INT < 24) return
    runCatching { if (!b.isRecycled) b.prepareToDraw() }
}

/**
 * Update 207: the two pictures a 3D case ([Case3D]) is drawn with, worked out the way it does — its front (the game's box
 * scan with Original cases on and [realFront], else [cover]) and its spine (the real spine scan, else the strip cut from
 * its box scans) — so they can be decoded ahead under the same memory keys ([warmCase3d]). Keep in step with Case3D.
 */
internal fun case3dModels(g: com.shelf.launcher.data.Game, cover: String?, scans0: List<Pair<String, String>>?, realFront: Boolean): Triple<String?, String?, String?> {
    val f = com.shelf.launcher.data.Features
    val scans = scans0.withoutFlat()
    // (Update 235, #24: not with a cover you picked for the game — its cover is the case front, see UserCovers.)
    // (Update 485: as Case3D — a cover whose shape is over 8 % off the case's gives way to the box-front scan.)
    val coverOff = CoverAspects.rawOf(cover)?.let { a -> val c = case3dAspect(g, false); a > 0f && c > 0f && kotlin.math.abs(a / c - 1f) > 0.08f } == true
    val front = (if (((realFront && UserCovers.of(g.stableKey) == null && f.originalCases.state.value) || coverOff) && !LookStyles.caseForAll() && !androidOwnCase(g.platform))
        BoxTexture.front(scans, g.platform) else null) ?: cover
    val spine = if (LookStyles.spineForAll()) null
        else scans?.firstOrNull { it.first == "Spine" }?.second ?: if (f.originalCases.state.value) BoxTexture.spine(scans, g.platform) else null
    // (Update 208: and its back — the scanned one Case3D asks for at once — so a turned case has it.)
    val back = runCatching { defaultCaseBack(g, scans, cover, case3dAspect(g, false)) as? String }.getOrNull()
    return Triple(front, spine, back)
}

/** 886: one case to make ready: the game, its [cover], its [scans] (null: not looked up yet) and whether its own box front goes on it. */
internal class CaseWarm(val g: com.shelf.launcher.data.Game, val cover: String?, val scans: List<Pair<String, String>>?, val realFront: Boolean)

/**
 * 886 (D867): the finished fronts of [cases], nearest first - read, a whole wrap cut, with the console's band, at the case's shape - made as [Case3D]
 * makes them and kept by the same names ([DerivedArt.putModel]). Only the pictures were read ahead ([warmCase3d]): a category still opened on an
 * empty case for the frames its front took to make. Two at a time, away from the screen's thread; stops with its caller.
 */
internal suspend fun warmCaseFaces(context: android.content.Context, cases: List<CaseWarm>, smallOnly: Boolean = false) {
    if (cases.isEmpty() || TestHooks.warmMode == "off") return
    for (pair in cases.distinctBy { it.g.stableKey }.chunked(2)) kotlinx.coroutines.coroutineScope {
        for (w in pair) launch(kotlinx.coroutines.Dispatchers.IO) {
            try { warmCaseFace(context, w, smallOnly) } catch (c: kotlinx.coroutines.CancellationException) { throw c } catch (_: Exception) { } catch (_: OutOfMemoryError) { }
        }
    }
}

/** One of [warmCaseFaces]. Keep in step with Case3D's front. [smallOnly] (912): only its small copy is kept ([SmallFronts]), for a game far along the row. */
private suspend fun warmCaseFace(context: android.content.Context, w: CaseWarm, smallOnly: Boolean) {
    val g = w.g
    val scans = w.scans ?: HomeScans.map[g.stableKey]
    val spec = CaseCatalog.forGame(g)
    val aspect = case3dAspect(g, false)
    val cover = liveArt(w.cover)
    // (A cover alone gives way to the box front when it is far off the case's shape: its shape has to be known, as Case3D looks first.)
    if (!w.realFront && cover != null && CoverAspects.rawOf(cover) == null) softPicture(context, cover, 480, true)?.let { CoverAspects.note(cover, it.width.toFloat(), it.height.toFloat()) }
    val url = case3dModels(g, cover, scans, w.realFront).first
    val ownFront = url != null && url != cover
    val smallKey = SmallFronts.key(g, gameDisplayName(g.name), url)
    if (smallOnly && SmallFronts.peek(smallKey) != null) return
    val userFront = com.shelf.launcher.data.PhysicalOverrides.inUse(g.stableKey).keys.any { it == "Box" || it == BoxTexture.LABEL }
    val tpl = caseTemplateOf(g.platform, spec).takeIf { !ownFront && !userFront }
    val fit = tpl?.takeIf { it.isOwn() && com.shelf.launcher.data.Features.ownCaseFit.state.value }?.fitTo(SGDB_COVER_ASPECT)
    val band = tpl?.let { CaseBands.of(context, it, fit) }
    val used = tpl.takeIf { band != null }
    suspend fun keep(model: String, ratio: Float?, noArt: Boolean, picture: suspend () -> android.graphics.Bitmap?) {
        val shape = caseFrontShape(spec, used, ratio, aspect)
        val kind = caseFaceKind(shape, used, fit, spec)
        DerivedArt.peekModel<android.graphics.Bitmap>(model, kind)?.let { SmallFronts.note(smallKey, it); return }
        val f = picture() ?: return
        kotlinx.coroutines.withContext(CasePaint) { makeCaseFace(f, shape, band, tpl, fit, spec, noArt, if (smallOnly) SMALL_FACE else 600).let {
            SmallFronts.note(smallKey, it)
            if (!smallOnly) (if (it === f) it else onGpu(it)).let { face -> DerivedArt.putModel(model, kind, face); prepareSoft(face) }
            // (918, D965: the big one was only made for its small copy - up to 48 of them, 1.3 MB each, waited for the garbage collector)
            if (smallOnly && it !== f) it.recycle()
            // (920, D965: and the drawing it was made from. Never a picture read from a file: that is the picture cache's own.)
            if (smallOnly && noArt) f.recycle()
        } }
    }
    if (url == null && g.sourceType == com.shelf.launcher.data.SourceType.APP) {
        // (887, D876: an app has its icon, no picture: its case stood empty for the frames its front took.)
        val pkg = g.packageName ?: return
        val icon = AppIconCache.cachedIcon(pkg) ?: AppIconCache.loadIcon(context, pkg) ?: return
        val title = gameDisplayName(g.name)
        keep(appFrontKey(title, pkg, g.hue, AppIconCache.version), null, true) { plainFront(title, g.hue, icon.asAndroidBitmap()) }
        return
    }
    if (url == null) {
        if (!com.shelf.launcher.data.Features.caseConsoleFront.state.value || g.sourceType == com.shelf.launcher.data.SourceType.APP || com.shelf.launcher.data.isCollectionKey(g.platform)) return
        val pic = consoleBitmap(context, g.platform)
        val title = gameDisplayName(g.name); val shape = drawnFrontShape(tpl, fit, spec, aspect)
        keep(drawnFrontKey(title, g.platform, pic != null, shape), null, true) { if (smallOnly) drawnConsoleFrontSmall(context, title, g.platform, pic, shape) else drawnConsoleFront(context, title, g.platform, pic, shape) }
        return
    }
    suspend fun read(m: String) = softPicture(context, m, 480, true)?.also { FrontShapes.note(m, it.width.toFloat() / it.height.coerceAtLeast(1)) }
    var pic: android.graphics.Bitmap? = null
    val ratio = FrontShapes.of(url) ?: read(url)?.let { pic = it; FrontShapes.of(url) } ?: return
    if (spec != null && spec.shell != CaseShell.JEWEL && BoxTexture.parse(url) == null && !BoxTexture.frontCutFailed(url) && looksUnfolded(ratio, spec.aspect)) {
        val m = BoxTexture.model(url, BoxPart.FRONT, g.platform)
        val cut = read(m)
        if (cut != null) { keep(m, FrontShapes.of(m), false) { cut }; return }
    }
    keep(url, ratio, false) { pic ?: read(url) }
}

/**
 * Update 207: decodes the 3D cases' fronts and spines ahead ([case3dModels]: front 480 px trimmed, spine 600 px — the sizes
 * and keys Case3D reads), so cases sliding in or a category opening show their print at once. They were warmed with the
 * flat cover only: on a category switch every case stood as bare plastic while its box scan and spine were read.
 */
internal fun warmCase3d(context: android.content.Context, models: List<Triple<String?, String?, String?>>, backs: Boolean = true, prepare: Boolean = true) {
    warmSoft(context, models.mapNotNull { it.first }.distinct(), 480, trim = true, prepare = prepare)
    warmSoft(context, models.mapNotNull { it.second }.distinct(), 600, prepare = prepare)
    if (backs && !com.shelf.launcher.device.MemoryBudget.small(context)) warmSoft(context, models.mapNotNull { it.third }.distinct(), 480)
}

/**
 * Update 460 (owner, KONKR Pocket: "when scrolling, first the games appear as blocks and then as games with the right
 * artwork" in the case layouts): Case flow, Case stacks and Rental shop drew their 3D cases without decoding the cases
 * ahead — each case sliding in stood as bare plastic until its front and spine were read. The cases [reach] either side of
 * [focus] are decoded ahead now, as the carousel's Box flow does ([warmCase3d]); worked out away from the screen's thread,
 * a moment after the move so the move's own frame comes first.
 */
@androidx.compose.runtime.Composable
internal fun WarmCaseNeighbours(c: StyleCtx, focus: Int, reach: Int, loop: Boolean, realFront: Boolean, /** 912: the pictures they are made from too, or only the finished fronts (Case stacks: one case at a time, KONKR's memory, D137). */ pictures: Boolean = true) {
    val context = LocalContext.current
    val games = c.games
    // (Update 461, D137: 460's decoding ahead held ~90-110 MB more than the RC on the KONKR with no lasting gain. Now:
    // at most [WARM_REACH_MAX] cases ahead in the direction you move and one behind, fronts and spines only (a back shows
    // only once a case is turned), and the pictures it decoded for cases that are now far away are let go — WarmWindow.)
    val window = androidx.compose.runtime.remember { WarmWindow() }
    // (Update 489, K4: the named spines of the cases ahead — nearest first, through the same bounded cache (SpineCache,
    // ~118 kept). 489b: in their own effect, before and apart from the pictures: a held D-pad moves faster than the case
    // pictures decode, so behind them the spines were never reached (Thor: 11 of 80 still shown nameless).)
    val spineWindow = androidx.compose.runtime.remember { WarmWindow() }
    androidx.compose.runtime.LaunchedEffect(focus, games) {
        if (games.isEmpty() || TestHooks.warmMode == "off" || TestHooks.warmMode == "nospines") return@LaunchedEffect
        val idx = spineWindow.indices(focus, SPINE_AHEAD, games.size, loop)
            .sortedBy { i -> val d = kotlin.math.abs(i - focus); if (loop) minOf(d, games.size - d) else d }
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            for (g in idx.map { games[it] }.distinct()) {
                ensureActive()
                // (879: or its side laid out like the real ones, when it has no picture of its own.)
                if (caseSideFor(g)) {
                    if (HomeScans.known(g.stableKey) && HomeScans.map[g.stableKey]?.any { it.first == "Spine" } != true) warmCaseSide(context, g)
                    continue
                }
                val res = case3dSpineRes(g.platform) ?: continue
                if (OwnSpines.isOwn(res)) continue
                val title = gameDisplayName(g.name)
                val key = SpineCache.key(res, false, title, com.shelf.launcher.data.Packs.version.intValue)
                if (SpineCache.peekTitled(key) != null) continue
                SpineCache.titled(context, res, title, false, key)
                QaTrace.event("spine ahead", title.take(24))
            }
        }
    }
    androidx.compose.runtime.LaunchedEffect(focus, games, realFront) {
        if (games.isEmpty() || TestHooks.warmMode == "off") return@LaunchedEffect
        kotlinx.coroutines.delay(40)
        val idx = window.indices(focus, reach.coerceAtMost(WARM_REACH_MAX), games.size, loop)
        val near = idx.map { games[it] }.distinct()
        val models = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            near.map { g -> g.stableKey to case3dModels(g, c.cover(g), c.state.physicalMedia[g.stableKey], realFront && c.state.artOverrides[g.stableKey]?.cover == null) }
        }
        val at = near.sortedBy { g -> val i = games.indexOf(g); val d = kotlin.math.abs(i - focus.mod(games.size)); if (loop) minOf(d, games.size - d) else d }
        launch { warmCaseFaces(context, at.map { g -> CaseWarm(g, c.cover(g), c.state.physicalMedia[g.stableKey], realFront && c.state.artOverrides[g.stableKey]?.cover == null) }) }
        if (!pictures) return@LaunchedEffect
        warmCase3d(context, models.map { it.second }, backs = false, prepare = TestHooks.warmMode != "noprepare")
        val loader = coil.Coil.imageLoader(context)
        for ((k, m) in models) window.remember(k, listOfNotNull(m.first?.let { softKey(480, it, true) }, m.second?.let { softKey(600, it, false) }))
        // Pictures decoded here for cases far from the one in focus (beyond three times the reach) leave the memory cache.
        val keep = window.keepKeys(focus, reach.coerceAtMost(WARM_REACH_MAX) * 3 + 2, games, loop)
        for (key in window.release(keep)) loader.memoryCache?.remove(coil.memory.MemoryCache.Key(key))
    }
    // 912 (D954): once you stand still, the fronts with a name of the games further along the row, small: with a direction held the games come
    // faster than their fronts are painted, and those without a cover went by as empty coloured cases.
    // (917: by the handheld's own memory - the AYN Thor with 16 GB counted as small, since Android gives one app 256 MB there.)
    val little = androidx.compose.runtime.remember { com.shelf.launcher.device.MemoryBudget.littleRam(context).also { if (!it) SmallFronts.plenty() } }
    val far = if (little) SMALL_AHEAD / 3 else SMALL_AHEAD
    // 917: and once for every console in the row, what its cases show until their own front is made.
    androidx.compose.runtime.LaunchedEffect(games) {
        if (games.isEmpty() || TestHooks.warmMode == "off" || !com.shelf.launcher.data.Features.caseConsoleFront.state.value) return@LaunchedEffect
        kotlinx.coroutines.withContext(CasePaint) {
            for (g in games.asSequence().filter { it.sourceType != com.shelf.launcher.data.SourceType.APP && !com.shelf.launcher.data.isCollectionKey(it.platform) }.distinctBy { it.platform }.take(40).toList()) {
                ensureActive()
                val spec = CaseCatalog.forGame(g); val tpl = caseTemplateOf(g.platform, spec)
                val fit = tpl?.takeIf { it.isOwn() && com.shelf.launcher.data.Features.ownCaseFit.state.value }?.fitTo(SGDB_COVER_ASPECT)
                runCatching { SmallFronts.makeStand(context, g.platform, consoleBitmap(context, g.platform), drawnFrontShape(tpl, fit, spec, case3dAspect(g, false))) }
            }
        }
    }
    androidx.compose.runtime.LaunchedEffect(focus, games) {
        if (games.isEmpty() || TestHooks.warmMode == "off") return@LaunchedEffect
        kotlinx.coroutines.delay(700)
        val near = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            (1..far).flatMap { listOf(focus + it, focus - it) }.mapNotNull { i -> games.getOrNull(if (loop) i.mod(games.size) else i) }.distinctBy { it.stableKey }
        }
        warmCaseFaces(context, near.filterIndexed { i, g -> c.cover(g) == null || (!little && i < SMALL_AHEAD / 2) }.map { g -> CaseWarm(g, c.cover(g), c.state.physicalMedia[g.stableKey], realFront && c.state.artOverrides[g.stableKey]?.cover == null) }, smallOnly = true)
    }
}

/** 912: how far along the row the small fronts of games without a cover are made. */
internal const val SMALL_AHEAD = 48

/** Update 461 (D137): the largest number of cases decoded ahead of the one in focus. */
internal const val WARM_REACH_MAX = 6

/** Update 489b (K4): how many named spines ahead of the scroll [WarmCaseNeighbours] makes (cheap; same bounded cache). */
internal const val SPINE_AHEAD = 8

/**
 * Update 461 (D137): which cases [WarmCaseNeighbours] decodes and which of its pictures it lets go (pure apart from its own
 * memory — unit-tested). Moving right: [reach] cases to the right and one to the left (and the other way round); standing
 * still (the first time): half the reach either side.
 */
internal class WarmWindow {
    private var last = -1
    private val byGame = LinkedHashMap<String, List<String>>()

    fun indices(focus: Int, reach: Int, size: Int, loop: Boolean): List<Int> {
        val dir = if (last < 0 || last == focus) 0
            else if (loop && size > 0) (focus - last).mod(size).let { d -> if (d <= size / 2) 1 else -1 }
            else if (focus > last) 1 else -1
        last = focus
        val r = reach.coerceAtLeast(1)
        val range = when (dir) { 1 -> (focus - 1)..(focus + r); -1 -> (focus - r)..(focus + 1); else -> (focus - (r + 1) / 2)..(focus + (r + 1) / 2) }
        return range.mapNotNull { i -> if (loop && size > 0) i.mod(size) else i.takeIf { it in 0 until size } }.distinct()
    }

    fun remember(game: String, keys: List<String>) { byGame.remove(game); byGame[game] = keys }

    fun keepKeys(focus: Int, keepReach: Int, games: List<com.shelf.launcher.data.Game>, loop: Boolean): Set<String> =
        ((focus - keepReach)..(focus + keepReach)).mapNotNull { i -> games.getOrNull(if (loop && games.isNotEmpty()) i.mod(games.size) else i)?.stableKey }.toSet()

    /** The picture keys of the remembered games not in [keep], forgotten here and returned (to be removed from memory). */
    fun release(keep: Set<String>): List<String> {
        val gone = byGame.keys.filter { it !in keep }
        val out = ArrayList<String>()
        for (g in gone) byGame.remove(g)?.let { out += it }
        // the keys still used by a kept game stay
        val inUse = byGame.values.flatten().toSet()
        return out.filter { it !in inUse }
    }

    fun warmedGames(): Set<String> = byGame.keys.toSet()
}

/** Update 202: the memory key of a [rememberSoftBitmap] / [warmSoft] picture (a trimmed cover has its own). */
internal fun softKey(maxSide: Int, url: String, trim: Boolean): String =
    "soft|$maxSide|" + (if (trim) TrimUniformMargins.KEY + "|" else "") + url

/**
 * The game's box in 3D from the template pack: [front] (a real box scan when [frontIsBox], else the cover inside
 * the system's printed border), the system's spine (or a plain one with [title]) and the glass overlay, turning
 * gently when [spin] is on. Returns false when the pack has no box for this console.
 */
@Composable
internal fun Box3D(
    tpl: BoxTpl, front: Any?, frontIsBox: Boolean, title: String, modifier: Modifier = Modifier, spin: Boolean = true,
    /** Decode size of the front picture: small for cards in a row / grid, bigger for the details page. */
    detail: Int = 360,
    /** The game's own spine (its spine scan or the strip cut from its full box scan, BoxTexture.kt); null: the system's. */
    realSpine: Any? = null,
    /** (Update 240, #26: the game's console, for the spine drawn when there's no picture of one: its colour and logo.) */
    platform: String? = null,
    /** 879: the game, for a side laid out like its console's real ones when it has no picture of its own (CaseSpines). */
    game: com.shelf.launcher.data.Game? = null
): Boolean {
    val overlay = com.shelf.launcher.ui.cachedImageResource(tpl.res)
    val sideOn = game != null && caseSideFor(game)
    val spineRes = if (sideOn) null else tpl.spineRes
    // (Update 131: your downloaded spine pack too — spineImage loads both kinds.)
    // (Update 134: the console's spine with the name made once, away from the screen's thread — SpineCache.)
    val tplSpine = rememberTitledSpine(spineRes, title, landscape = tpl.hSpine)
    val face = rememberBoxFace(tpl, front, frontIsBox, detail)
    // (Update 240, #26: loaded with its state, as Case3D's: while the game's real spine is on its way a neutral strip shows,
    // not the console's / plain one that then popped to the real one; one that can't load falls back to those.)
    val ownLoad = rememberSoftLoad(realSpine, 720)
    val ownSpine = ownLoad.bitmap
    val spinePending = realSpine != null && !ownLoad.done
    val side = game?.let { rememberCaseSide(it, title, caseSideAspect(it), sideOn && ownSpine == null && !spinePending) }
    val density = LocalDensity.current
    val context = LocalContext.current
    // The spine picture (the game's own, else the system's strip, else Voltcap's console spine with the name), turned for
    // landscape boxes.
    val spineBmp: android.graphics.Bitmap = remember(ownSpine, tplSpine, title, tpl.hSpine, spinePending, platform, side) {
        // (Update 125: your own console spine gets the game's name written into the box you left for it.)
        if (ownSpine == null && spinePending) SpineCache.WAITING
        else if (ownSpine == null && side?.wanted == true) side.bitmap?.let { b -> DerivedArt.of(b, "orient2|${tpl.hSpine}") { orientSpine(b, landscape = tpl.hSpine) } } ?: SpineCache.WAITING
        else if (ownSpine == null && tplSpine.bitmap != null) tplSpine.bitmap
        // (Update 134: a plain dark strip, no name, for the moment the console's spine is being made.)
        else if (ownSpine == null && !tplSpine.done) SpineCache.WAITING
        // (Update 240, #26: no spine picture: the console's colour, the name down it and its logo at the foot (Case3D's
        // consoleSpine) — it was a plain dark strip with the name, the same for every console. Drawn standing at a
        // template box's usual spine shape, then turned to lie for a landscape box.)
        else (ownSpine ?: consoleSpine(context, platform?.let { LookStyles.spinePlatform(it) ?: it }, title, 0.1f)).let { b ->
            // Landscape boxes want a lying spine, the others a standing one: turn the picture whichever way it needs.
            // (Update 240: turned once per picture — DerivedArt — not again for every box showing it.)
            // (Update 298: a doubled scan — both of the insert's end flaps — cut to one spine first, singleSpine.)
            DerivedArt.of(b, "orient2|${tpl.hSpine}") { orientSpine(singleSpine(orientSpine(b, landscape = false)), landscape = tpl.hSpine) }
        }
    }
    val spinAnim = if (spin && !LocalLiteEffects.current) androidx.compose.animation.core.rememberInfiniteTransition(label = "box3d") else null
    val angle = spinAnim?.animateFloat(
        -7f, 7f,
        androidx.compose.animation.core.infiniteRepeatable(
            androidx.compose.animation.core.tween(3600, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "box3dAngle"
    )
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val w = minOf(maxWidth, maxHeight * tpl.aspect)
        val h = w / tpl.aspect
        Box(
            Modifier.size(w, h)
                .graphicsLayer {
                    // Read here (draw phase): the turn never recomposes anything.
                    rotationY = angle?.value ?: 0f
                    flatTextFor3d()
                    cameraDistance = 14f * density.density
                }
                .drawBehind {
                    val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG or android.graphics.Paint.ANTI_ALIAS_FLAG)
                    drawIntoCanvas { canvas ->
                        val nc = canvas.nativeCanvas
                        fun warp(bmp: android.graphics.Bitmap, q: FloatArray) {
                            val src = floatArrayOf(0f, 0f, bmp.width.toFloat(), 0f, bmp.width.toFloat(), bmp.height.toFloat(), 0f, bmp.height.toFloat())
                            val dst = FloatArray(8) { i -> q[i] * (if (i % 2 == 0) size.width else size.height) }
                            val m = android.graphics.Matrix()
                            if (m.setPolyToPoly(src, 0, dst, 0, 4)) {
                                nc.save(); nc.concat(m); nc.drawBitmap(bmp, 0f, 0f, paint); nc.restore()
                            }
                        }
                        warp(spineBmp, tpl.spine)
                        val f = face
                        if (f != null) warp(f, tpl.front) else {
                            // Still loading: the front as a faint panel.
                            val path = android.graphics.Path().apply {
                                moveTo(tpl.front[0] * size.width, tpl.front[1] * size.height)
                                lineTo(tpl.front[2] * size.width, tpl.front[3] * size.height)
                                lineTo(tpl.front[4] * size.width, tpl.front[5] * size.height)
                                lineTo(tpl.front[6] * size.width, tpl.front[7] * size.height)
                                close()
                            }
                            // (Update 119: a light see-through panel, not a black one, for the moment it takes.)
                            nc.drawPath(path, android.graphics.Paint().apply { color = 0x40C8CCD6 })
                        }
                    }
                    drawImage(overlay, dstSize = IntSize(size.width.toInt(), size.height.toInt()))
                }
        )
    }
    return true
}

/** [src] cut in the middle to [aspect] (width / height), no stretching. */
private fun cropToAspect(src: android.graphics.Bitmap, aspect: Float): android.graphics.Bitmap {
    val cur = src.width.toFloat() / src.height
    if (aspect <= 0f || kotlin.math.abs(cur - aspect) < 0.02f) return src
    val w = if (cur > aspect) (src.height * aspect).toInt().coerceAtLeast(1) else src.width
    val h = if (cur > aspect) src.height else (src.width / aspect).toInt().coerceAtLeast(1)
    return runCatching { android.graphics.Bitmap.createBitmap(src, (src.width - w) / 2, (src.height - h) / 2, w, h) }.getOrDefault(src)
}

/** The box's front face, put together once per picture: the cover in the system's printed frame window (or the box scan). */
@Composable
private fun rememberBoxFace(tpl: BoxTpl, front: Any?, frontIsBox: Boolean, detail: Int): android.graphics.Bitmap? {
    val frameRes = tpl.frameRes
    val framePic: ImageBitmap? = if (frameRes != null && !frontIsBox) com.shelf.launcher.ui.cachedImageResource(frameRes) else null
    // (Update 202: the cover / box scan with flat strips in its file trimmed off, TrimMargins.kt; the window below already
    // fills with a centred crop, never stretched.)
    val art = rememberSoftBitmap(front, detail, trim = true)
    return remember(art, framePic) {
        val src = art ?: return@remember null
        val frame = framePic?.asAndroidBitmap()
        val win = tpl.frameWin
        // Update 202: a cover that is a box scan already (the case front's own shape, its own band and logo — as the flat
        // case tells it, isBoxFront) is the whole front: the template's band over it printed the console's band twice.
        val scanShaped = frame != null && looksLikeBoxFront(tpl.frameAspect, src.width.toFloat() / src.height.coerceAtLeast(1))
        if (frame == null || win == null || scanShaped) {
            // A ready-made box scan: cut to the template front's real proportions so the corners map without squashing it.
            if ((frontIsBox || scanShaped) && tpl.frameRes != null) cropToAspect(src, tpl.frameAspect) else src
        } else runCatching {
            val w = 600; val h = (600 / tpl.frameAspect).toInt().coerceIn(200, 1400)
            val out = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
            val c = android.graphics.Canvas(out)
            c.drawColor(android.graphics.Color.BLACK)
            val dst = android.graphics.RectF(win[0] * w, win[1] * h, win[2] * w, win[3] * h)
            // Cover cropped to fill the window (no stretching).
            val sw = src.width.toFloat(); val sh = src.height.toFloat()
            val scale = maxOf(dst.width() / sw, dst.height() / sh)
            val cw = dst.width() / scale; val ch = dst.height() / scale
            val sx = (sw - cw) / 2f; val sy = (sh - ch) / 2f
            val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG or android.graphics.Paint.ANTI_ALIAS_FLAG)
            c.drawBitmap(src, android.graphics.Rect(sx.toInt(), sy.toInt(), (sx + cw).toInt(), (sy + ch).toInt()), dst, paint)
            c.drawBitmap(frame, null, android.graphics.RectF(0f, 0f, w.toFloat(), h.toFloat()), paint)
            out
        }.getOrDefault(src)
    }
}

/**
 * The game's box seen straight from the front (grids and rows): its face — the box scan, or the cover in the
 * system's printed frame — as a free-standing object with a thin plastic edge, a glass sheen and a soft shadow,
 * no spine, never turned. Returns false while there's nothing to show yet.
 */
@Composable
internal fun FrontBox(
    tpl: BoxTpl, front: Any?, frontIsBox: Boolean, modifier: Modifier = Modifier, detail: Int = 360,
    /** The game's console, for its real front proportions when the template has no cover frame (null: from the outline). */
    platform: String? = null
) {
    val face = rememberBoxFace(tpl, front, frontIsBox, detail)
    val img = remember(face) { face?.asImageBitmap() }
    // The template pack's own case (its glass overlay): its front, straightened so it faces you, laid over the face.
    val overlay = com.shelf.launcher.ui.cachedImageResource(tpl.res)
    // The front's real proportions, from the template's front corners (TL, TR, BR, BL; x is a share of the width).
    val q = tpl.front
    fun dist(ax: Float, ay: Float, bx: Float, by: Float) = kotlin.math.hypot(((bx - ax) * tpl.aspect).toDouble(), (by - ay).toDouble()).toFloat()
    val frontW = (dist(q[0], q[1], q[2], q[3]) + dist(q[6], q[7], q[4], q[5])) / 2f
    val frontH = (dist(q[0], q[1], q[6], q[7]) + dist(q[2], q[3], q[4], q[5])) / 2f
    // The cover template's own proportions when there is one (the outline above is foreshortened by the box's angle).
    // (Update 229, #27: without a cover frame, the console's real box shape — the outline is drawn at an angle, so an N64 or PS2 box came out squashed.)
    val realAspect = if (tpl.frameRes == null) (MediaCovers.of(platform)?.frontAspect ?: realCaseMm(platform)?.let { it.first / it.second }) else null
    val aspect = if (tpl.frameRes != null) tpl.frameAspect.coerceIn(0.4f, 2.5f)
        else if (realAspect != null && realAspect > 0f) realAspect.coerceIn(0.4f, 2.5f)
        else if (frontH > 0f) (frontW / frontH).coerceIn(0.4f, 2.5f) else 0.7f
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val w = minOf(maxWidth, maxHeight * aspect)
        val h = w / aspect
        // Update 119: while the face is being put together, the picture itself (usually already loaded) shows in the
        // case's place — not a dark panel first.
        if (face == null && front != null) coil.compose.AsyncImage(
            // (Update 202: trimmed like the face it stands in for.)
            mediaArtModel(front, trim = true), null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, // (Update 157; 159: the scale was inside the comment)
            modifier = Modifier.size(w, h).clip(androidx.compose.foundation.shape.RoundedCornerShape(3.dp))
        )
        Box(
            Modifier.size(w, h).drawBehind {
                val r = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())
                // Soft shadow under it.
                drawRoundRect(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.35f), androidx.compose.ui.geometry.Offset(3.dp.toPx(), 5.dp.toPx()), size, r)
                drawIntoCanvas { canvas ->
                    val nc = canvas.nativeCanvas
                    val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG or android.graphics.Paint.ANTI_ALIAS_FLAG)
                    nc.save()
                    nc.clipRect(0f, 0f, size.width, size.height)
                    // The face, cropped to the case's front (never squashed).
                    val f = face
                    if (f != null) {
                        val scale = maxOf(size.width / f.width, size.height / f.height)
                        val cw = size.width / scale; val ch = size.height / scale
                        val sx = (f.width - cw) / 2f; val sy = (f.height - ch) / 2f
                        nc.drawBitmap(f, android.graphics.Rect(sx.toInt(), sy.toInt(), (sx + cw).toInt(), (sy + ch).toInt()), android.graphics.RectF(0f, 0f, size.width, size.height), paint)
                    }
                    // The case: the overlay picture mapped so its front quad fills this rectangle (the spine falls outside).
                    val ob = overlay.asAndroidBitmap()
                    val src = FloatArray(8) { k -> q[k] * (if (k % 2 == 0) ob.width else ob.height) }
                    val dst = floatArrayOf(0f, 0f, size.width, 0f, size.width, size.height, 0f, size.height)
                    val m = android.graphics.Matrix()
                    if (m.setPolyToPoly(src, 0, dst, 0, 4)) { nc.concat(m); nc.drawBitmap(ob, 0f, 0f, paint) }
                    nc.restore()
                }
            }
        )
    }
}

/**
 * The game's box on a card. Seen from the front (default): the console's printed cover frame with the game's cover in
 * its window — no spine beside it. With "Box turned to show its spine" the template pack's 3D box stands still, seen a
 * little from the side, so its real spine shows. With "Disc in its case" on, disc games show the case with the spinning
 * disc half out of it. [real] ("Box art · real sizes"): the case drawn at its real size against the biggest one shown,
 * standing on the slot's floor. [caseModifier] goes on the flat case itself (the focus frame hugs the case, not the
 * slot round it). [cover] goes into the system's cover template (covers first, else the box [scan]).
 * False when there's nothing to draw a box with.
 */
@Composable
internal fun CaseArt(
    platform: String?, cover0: Any?, scan: Any?, modifier: Modifier = Modifier, title: String = "", detail: Int = 360,
    real: RealCaseRef? = null, caseModifier: Modifier = Modifier,
    /** The game's own spine (BoxTexture.spine), for the box turned to its side. */
    spine: Any? = null,
    /**
     * (Update 240, #27/#58: the game itself and its scans, where the caller has them (the Grid, the carousels): a box whose
     * template is drawn lying on its back (N64 / SNES: the pack's 3D box seen from above, its spine the long edge in front)
     * stands as a real 3D case of its catalog shape instead, turned to show its real spine, with "Box turned to show its
     * spine" on. Without them the template's box is drawn as before.)
     */
    game: com.shelf.launcher.data.Game? = null,
    physical: List<Pair<String, String>>? = null,
    /**
     * Update 151: draw the game in its 3D case from your shape library (where there's one). Off for every caller now: Real
     * cases and Cases · real sizes are flat for every console (a PS2 game stood as a 3D case among flat ones); the 3D
     * cases belong to the 3D models look (mediaFor); 3D case + disc draws the template's 3D box for every console.
     */
    // (Update 159: on with R1 › 3D in a case look, Features.caseModels3d. Update 200: ignored — the pre-rendered 3D cases
    // are retired with the R1 3D tile; every case look draws the drawn cases. Kept so callers needn't change.)
    @Suppress("UNUSED_PARAMETER") models3d: Boolean = false
): Boolean {
    // Update 129: one console's case picked for all (R1 › Case): every game's cover in that case, never its own scan.
    val casePlatform = LookStyles.casePlatform(platform)
    val forAll = LookStyles.caseForAll()
    // (Update 235, #24: a cover you picked for the game (UserCovers) goes into the case template, never under its box scan:
    // with Original cases on the scan won and your cover showed only while the scan loaded. Every case look comes here —
    // the cards of every layout, the Grid, the TV room, the style homes — so the callers needn't be told.)
    EnsureUserCovers()
    // (Update 325, Toni: "the cutting for custom uploaded cases — fit, and the back usable too": a cover you picked or
    // uploaded that is the whole wrap — back | spine | front — goes into the case as its front, cut out as the scans are.)
    // (Update 330, Toni: "an autofit to the case when uploading the case scan from other sources as well — the PS3 TNA
    // iMPACT isn't applied well": a cover from any source — another scraper, a scan picked in Artwork & details — that is
    // the whole wrap is cut to its front the same way. Your own uploads are measured at once; the others as soon as their
    // picture's shape is known (the first time it's drawn), so no extra decoding for every cover.)
    // (Update 331, Toni: "why does the TNA iMPACT still look weird": in the Classic row its whole wrap still stood in the
    // case — it is its box scan there (Artwork › Box front, or a scan from another source), which wasn't looked at, and a
    // cover whose shape wasn't known yet stayed whole until some other view had measured it. Both are measured now — a
    // small decode, only while the shape isn't known.)
    val cover = rememberWrapFront(if (cover0 is String) liveArt(cover0) else cover0, LookStyles.casePlatform(platform), decode = true) // (884, D868)
    // (Update 485, KONKR — Pokémon Silver in Case stacks: a cover you picked whose shape is far off the case's (a portrait
    // SteamGridDB grid on the square Game Boy Color box) was cut to it — its top and its "SILVER VERSION" foot lost. As in
    // Case3D (update 317's rule: over 8 % off), the game's box scan is the front then; a picked cover of the box's shape
    // stays the front as before.)
    // (Callers hand no scan with a picked cover — typedArtFor, update 235 — so the game's own box-front scan is looked up here.)
    val pickedOff = UserCovers.isPicked(cover0) && (cover0 as? String)?.let { CoverAspects.rawOf(it) }
        ?.let { a -> realCaseMm(casePlatform)?.let { (w, h) -> a > 0f && w > 0f && h > 0f && kotlin.math.abs(a / (w / h) - 1f) > 0.08f } } == true
    val ownScan = if (pickedOff && scan == null && game != null && !forAll && !androidOwnCase(platform))
        remember(game.stableKey, physical) { BoxTexture.front(physical ?: HomeScans.of(game.stableKey), platform) } else null
    val scanUse = scan ?: ownScan
    val caseScan = if (forAll || (UserCovers.isPicked(cover0) && (!pickedOff || scanUse == null))) null else rememberWrapFront(scanUse, LookStyles.casePlatform(platform), decode = true)
    val caseSpine = if (forAll) null else spine
    val mm = if (real != null) realCaseMm(casePlatform) else null
    // Update 141: in another console's case, only its shape — no branding — and the game's own console's logo.
    val owner = if (forAll && platform != null && casePlatform != platform) platform else null
    // (Update 141 / 151 / 159: the shape library's pre-rendered 3D case, with or without its disc, stood here with 3D
    // models or R1 › 3D on. Update 200: retired — the case looks always draw the drawn cases below.)
    var drawn = true
    androidx.compose.runtime.CompositionLocalProvider(LocalCaseOwner provides owner) {
        if (real == null || mm == null) drawn = CaseArtBody(casePlatform, cover, caseScan, modifier, title, detail, caseModifier, caseSpine, game, physical)
        else BoxWithConstraints(modifier, contentAlignment = Alignment.BottomCenter) {
            // Dp per mm: the biggest case shown just fits the slot; this one is its real size against it.
            val k = minOf(maxWidth / real.wMm, maxHeight / real.hMm)
            CaseArtBody(casePlatform, cover, caseScan, Modifier.size(k * mm.first, k * mm.second), title, detail, caseModifier, caseSpine, game, physical)
        }
    }
    return drawn
}

@Composable
private fun CaseArtBody(
    platform: String?, cover: Any?, scan: Any?, modifier0: Modifier, title: String, detail: Int, caseModifier: Modifier,
    spine: Any? = null, game: com.shelf.launcher.data.Game? = null, physical: List<Pair<String, String>>? = null
): Boolean {
    // Settings › Game look › "Case with its cartridge / disc" (update 93): the case standing still, its cartridge or disc
    // leaning against its lower right; only the cartridge / disc moves (spin / bounce as set).
    val shell = platform?.let { MediaShell.of(it) }
    if (MixConsoles.caseWithMedia(platform) && shell != null) {
        val cov0 = MediaCovers.used(platform)
        val box0 = MediaTemplates.of(platform)?.box
        // (Update 235, #27/#38: Voltcap's plain case too, for a console without a template case.)
        val plain0 = if (cov0 == null && box0 == null) plainCaseSpec(platform) else null
        if (cov0 == null && box0 == null && plain0 == null) return false
        val aspect = cov0?.frontAspectFor(cover ?: scan) ?: box0?.let { if (it.frameRes != null) it.frameAspect else it.aspect } ?: plain0?.aspect ?: 0.7f
        val round = shell.disc || shell == MediaShell.UMD
        // The cartridge / disc's height as a share of the case's, and its own width / height.
        // (Update 325: at its real size against the case — a PS1 CD nearly as tall as its jewel case; a UMD at its own shape.)
        val mFrac = mediaBesideFrac(shell, realCaseMm(platform), if (round) 0.6f else 0.5f)
        // (Update 325, Toni: "reuse the real DS model for the drawn ones, they look off": a cartridge / card beside its case
        // is the game's own piece — its console's real shell, as everywhere else (mediaFor) — not the template's drawing.)
        val cartPick = if (!round) mediaFor(platform, gameKey = game?.stableKey)?.takeIf { !it.shell.disc && it.shell != MediaShell.UMD } else null
        val mAspect = cartPick?.aspect ?: if (shell == MediaShell.UMD) shell.aspect else if (round) 1f else shell.aspect
        BoxWithConstraints(modifier0, contentAlignment = Alignment.Center) {
            val out = 0.62f
            // Update 144: the case as big as a case on its own in the same place; its cartridge / disc stuck out to the
            // right past the slot. (Update 331, Toni: "the CD behind the next game, or cut off half way — fix it": case and
            // cartridge / disc fit the slot together now, the piece whole beside its case.)
            val h = minOf(maxHeight, maxWidth / (aspect + mFrac * mAspect * out))
            val caseW = h * aspect
            val mH = h * mFrac
            val mW = mH * mAspect
            Box(
                Modifier.align(Alignment.CenterStart).wrapContentSize(Alignment.CenterStart, unbounded = true)
                    .offset(x = (maxWidth - caseW - mW * out) / 2).size(caseW + mW * out, h)
            ) {
                Box(Modifier.align(Alignment.TopStart).size(caseW, h)) {
                    CaseArtFace(platform, cover, scan, Modifier.fillMaxSize(), title, detail, caseModifier, allowDiscCase = false, spine = spine, game = game, physical = physical)
                }
                // The game's own cartridge / disc picture when it has one (update 104), else Voltcap's drawn one.
                // Update 173: matched to the case — the real cartridge / disc beside the game's real (scanned) case, Voltcap's
                // own beside its template case — whatever the drawn-media setting says.
                // (Update 202: not for an Android game — its scraped "cartridge" is store art, androidOwnCase.)
                val caseReal = com.shelf.launcher.data.Features.originalCases.state.value && scan != null && !LookStyles.caseForAll() && !androidOwnCase(platform)
                val ownMedia = if (caseReal) BoxTexture.mediaOfFront(scan) else null
                if (ownMedia != null) RealMediaPicture(ownMedia, round && shell != MediaShell.UMD, Modifier.align(Alignment.BottomEnd).offset(y = -h * 0.03f).size(mW, mH)) // (Update 325: a UMD photo never spins whole)
                else PhysicalMedia(
                    cartPick?.shell ?: shell, cover ?: scan, Modifier.align(Alignment.BottomEnd).offset(y = -h * 0.03f).size(mW, mH),
                    platform = cartPick?.platform ?: platform, caseCover = cover, title = game?.name ?: title
                )
            }
        }
        return true
    }
    // Settings › Game look › Moving discs, cartridges & cases: the box turns left and right and/or hops.
    val modifier = modifier0.caseMotion((cover?.hashCode() ?: 0) xor (platform?.hashCode() ?: 0))
    // (Update 325: its wobble turns the case in 3D — the view's own turn isn't handed to it then, only its wobble.)
    val caseSpin = rememberCaseSpin()
    if (caseSpin == null) return CaseArtFace(platform, cover, scan, modifier, title, detail, caseModifier, allowDiscCase = true, spine = spine, game = game, physical = physical)
    var drawn = false
    ProvidePieceTurn(null) {
        drawn = CaseArtFace(platform, cover, scan, modifier, title, detail, caseModifier, allowDiscCase = true, spine = spine, game = game, physical = physical, spinOf = caseSpin)
    }
    return drawn
}

/**
 * Update 325: [cover]'s front when it's the whole wrap (back | spine | front — far wider than [platform]'s real case
 * front), cut as the full box scans are (BoxTexture FRONT); else [cover] as it is.
 */
@Composable
internal fun rememberWrapFront(cover: Any?, platform: String?, decode: Boolean = true): Any? {
    val s = cover as? String ?: return cover
    if (platform == null || BoxTexture.parse(s) != null) return cover
    val real = CaseCatalog.frontAspect(platform) ?: realCaseMm(platform)?.let { it.first / it.second } ?: return cover
    // (Update 331: decoded small, and only while its shape isn't known — then remembered for every view, CoverAspects.)
    val known = CoverAspects.rawOf(s)
    val bmp = if (decode && known == null) rememberSoftBitmap(s, 160) else null
    if (known == null && bmp != null) androidx.compose.runtime.SideEffect { CoverAspects.note(s, bmp.width.toFloat(), bmp.height.toFloat()) }
    val raw = known ?: bmp?.let { it.width.toFloat() / it.height.coerceAtLeast(1) } ?: return cover
    return if (looksUnfolded(raw, real) && !BoxTexture.frontCutFailed(s)) BoxTexture.model(s, BoxPart.FRONT, platform) else cover
}

/**
 * Batch 520: true while [cover]'s shape is still unknown and could make it a whole wrap for [platform] ([rememberWrapFront]
 * with decode = false hands such a cover on as it is). Drawn hidden until measured ([CoverCase] hidden), so the whole wrap
 * never shows for a moment before its front. Reads CoverAspects (state), so it turns false by itself once noted.
 */
internal fun wrapShapePending(cover: Any?, platform: String?): Boolean {
    val s = cover as? String ?: return false
    if (platform == null || BoxTexture.parse(s) != null || CoverAspects.rawOf(s) != null) return false
    return CaseCatalog.frontAspect(platform) != null || realCaseMm(platform) != null
}

/** The case alone (as set: flat official case, 3D box, box turned to its spine, disc in its case). */
@Composable
private fun CaseArtFace(
    platform: String?, cover: Any?, scan: Any?, modifier: Modifier, title: String, detail: Int, caseModifier: Modifier,
    allowDiscCase: Boolean, spine: Any? = null, game: com.shelf.launcher.data.Game? = null, physical: List<Pair<String, String>>? = null,
    /** Update 325: the case's wobble (rememberCaseSpin) — a 3D case adds it to its turn, a front-facing one turns as a solid piece. */
    spinOf: (() -> Float)? = null
): Boolean {
    val turnedYaw: (() -> Float)? = spinOf?.let { s -> { TURNED_CASE_YAW + s() } }
    // (A front-facing case: its outline at a case's thickness, turned by its wobble.)
    val solidMod = if (spinOf != null) modifier.solidPiece(CASE_SOLID, withCartSpin = false, spinOf = spinOf) else modifier
    val tpl = MediaTemplates.of(platform)
    val cov = MediaCovers.used(platform)
    val use3d = com.shelf.launcher.data.Features.box3d.state.value
    // Update 143: a PlayStation case never shows its black PlayStation band — neither turned to its side nor printed down
    // the left of its cover scan (it's cut off): just the cover.
    val noBand = platform == "PS1"
    val turned = com.shelf.launcher.data.Features.boxSpine.state.value
    val side = turned && !noBand
    val box = tpl?.box
    val discCase = allowDiscCase && discCaseOn(tpl, platform)
    // (Update 280, Toni: "some games are shown from the side, some front — if side, all side": Cases · turned turned only
    // the consoles with a template box (PS2…); PS1, Android, PS3 / Xbox (plain cases) and the cover-template cases stayed
    // facing you. Every case is turned now: those as their real 3D case (Case3D, its catalog shape, its real spine),
    // as the N64 / SNES boxes already were. Only where the game is known (every home layout hands it in).)
    if (turned && game != null && !discCase && (box == null || noBand)) {
        Case3D(game, cover ?: scan, physical, TURNED_CASE_YAW, case3dAspect(game, false), modifier, pitch = 4f, realFront = scan != null, fill = 0.9f, yawOf = turnedYaw)
        return true
    }
    // The game's own scanned case (update 101, Settings › Game look › "Original cases"): the scan is the case, with its
    // own spine on the box turned to its side. Falls back to the template case when the scan can't be loaded or cut.
    var scanFailed by androidx.compose.runtime.remember(scan) { androidx.compose.runtime.mutableStateOf(false) }
    // (Update 240, #26: never the game's own with one console's spine picked for all, R1 › Spine — the scanned case's
    // turned box below was handed it then.)
    val ownSpine = if (LookStyles.spineForAll()) null else spine ?: BoxTexture.spineFor(scan)
    // (Update 235, #27/#38: a console with no template case (no cover template, no template box) — PS3 / PS4 / PS5, the
    // Xboxes, Neo Geo CD… — in Voltcap's plain case of its real shape and plastic (PlainCase): its scanned front under the
    // sleeve with Original cases on, else its cover. Here CaseArt drew nothing (false), so the cards fell back to a flat
    // cover — or the turned "Box (3D)" picture — cut to the slot.)
    val plain = if (box == null && cov == null) plainCaseSpec(platform) else null
    if (plain != null) {
        val useScan = com.shelf.launcher.data.Features.originalCases.state.value && scan != null && !androidOwnCase(platform)
        PlainCase(plain, if (useScan) scan else cover ?: scan, CaseArtPlaceholder, solidMod, caseModifier, fallback = cover)
        return true
    }
    // (Update 240, #27/#58: "Box turned to show its spine" on a console whose template box lies on its back (BoxTpl.hSpine:
    // N64, SNES — the pack's box seen from above, its long edge in front): in a Grid of standing cases GoldenEye's N64 box
    // lay flat, squashed to a strip half its height. With the game known it stands as Case3D — its catalog shape (181 ×
    // 127 × 32 mm for an N64 box) and region, its scanned front (or cover) fitted in, its real spine on its side — turned
    // as the other boxes are. The scan is used only where this case look would use it (the [scan] handed in).)
    if (side && box != null && box.hSpine && game != null && !discCase) {
        Case3D(game, cover ?: scan, physical, TURNED_CASE_YAW, case3dAspect(game, false), modifier, pitch = 4f, realFront = scan != null, fill = 0.9f, yawOf = turnedYaw)
        return true
    }
    // Update 202: never for an Android game — its case is Voltcap's own (androidOwnCase): WWE All Stars' scraped store
    // art stood in the Thor's case stacks as a plain white "scanned case", without the Android band.
    if (com.shelf.launcher.data.Features.originalCases.state.value && scan != null && !scanFailed && !discCase && !androidOwnCase(platform)) {
        if (side && box != null) {
            Box3D(box, scan, true, title, modifier, spin = false, detail = detail, realSpine = ownSpine, platform = platform, game = game)
            return true
        }
        // (Update 104: no drawn 3D box round the scan any more — the scan itself, as the case.)
        val aspect = cov?.frontAspect ?: box?.let { if (it.frameRes != null) it.frameAspect else null } ?: realCaseMm(platform)?.let { it.first / it.second } ?: 0.7f
        ScanCase(scan, aspect, solidMod, caseModifier, onFail = { scanFailed = true }, cover = cover, cutLeft = if (noBand) PS1_BAND else 0f, platform = platform)
        return true
    }
    // The official case, as on a shelf, facing you: the console's printed cover frame (its banner and logo) with the
    // game's cover in its window. The spine only shows on the 3D box seen from the side ("Box turned to show its spine").
    if (cov != null && !discCase && (box == null || (!use3d && !side))) {
        CoverCase(cov, cover ?: scan, CaseArtPlaceholder, solidMod, caseModifier = caseModifier, title = title) // (835, D611: its name while it has no cover)
        return true
    }
    if (box == null) return false
    val (front, isBox) = boxFront(box, cover, scan)
    // Update 151: 3D case + disc — the 3D box with the disc half out of it (DiscCase3D.kt); PS1 keeps its flat case.
    if (discCase && disc3dOn(platform) && platform != "PS1") DiscInBox3D(tpl!!, cover, scan, !scanFailed, modifier, title, detail, platform)
    else if (discCase) DiscInCase(
        tpl!!, front, isBox, cover ?: scan, modifier, title, detail,
        // Update 104: the game's own case scan and its own disc picture, when there are.
        caseScan = if (com.shelf.launcher.data.Features.originalCases.state.value && !scanFailed) scan else null,
        realDisc = BoxTexture.mediaFor(scan),
        caseAspect = cov?.frontAspect ?: realCaseMm(platform)?.let { it.first / it.second },
        platform = platform,
        // (Update 202: its real spine on the 3D box's side, as the closed case shows it.)
        realSpine = if (!LookStyles.spineForAll()) ownSpine else null
    )
    // (Update 202: the game's real spine whatever Original cases says, as its closed case and the Spines look show it —
    // not with one console's spine picked for all.)
    else if (side) Box3D(box, front, isBox, title, modifier, spin = false, detail = detail, realSpine = if (!LookStyles.spineForAll()) ownSpine else null, platform = platform, game = game)
    else FrontBox(box, front, isBox, solidMod, detail, platform = platform) // (Update 229, #27)
    return true
}

internal val CaseArtPlaceholder = androidx.compose.ui.graphics.Brush.verticalGradient(listOf(androidx.compose.ui.graphics.Color(0xFF2A2D38), androidx.compose.ui.graphics.Color(0xFF181A22)))
