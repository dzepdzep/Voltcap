package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest

/**
 * Batch 523 (owner, WWE SmackDown popup: "empty grey bars around the cover", "an image floating inside a large empty box"):
 * Smart Fill — how a popup's picture fills the room a style gives it, whatever the picture's shape.
 *
 *  - A centred crop that cuts little ([MAX_CROP] of the picture or less) fills the room edge to edge. A portrait cover cut to
 *    a wider room keeps its upper part (the title / logo sit there) rather than its exact middle.
 *  - A crop that would cut more keeps the WHOLE picture in front of a soft, darkened copy of itself filling the room (the
 *    same artwork, blurred by decoding it tiny and letting it scale up — every Android version, no per-frame blur cost),
 *    so there is never a grey or black bar.
 *  - Never stretched: only Crop and Fit are used. No picture: [noArt] (each style's own purposeful plate).
 * The picture's shape is the one the home already measured (CoverAspects) or the one it reports when it loads; until it is
 * known the whole picture shows over its soft copy (the safe form), then the crop if it qualifies.
 */
internal object SmartFill {
    /** The largest share of the picture a fill may cut away before the whole picture is kept instead. */
    const val MAX_CROP = 0.16f

    /** Share of a picture of shape [art] (w / h) cut away when it fills a room of shape [room] by a centred crop. Pure. */
    fun cropLoss(art: Float, room: Float): Float = when {
        art <= 0f || room <= 0f || !art.isFinite() || !room.isFinite() -> 0f
        art > room -> 1f - room / art
        else -> 1f - art / room
    }

    /** Whether the picture fills by a crop (true) or shows whole over its soft copy (false). Pure. */
    fun fills(art: Float, room: Float, maxCrop: Float = MAX_CROP): Boolean =
        if (maxCrop == SCENERY && art > 0f && room.isFinite() && room >= art) true else cropLoss(art, room) <= share(maxCrop)

    /**
     * 868: scenery's [maxCrop] ([maxCropFor]): up to 45 % off its sides - and in a room wider than itself as much off its top and foot as the
     * room asks: in a window's wide band (Case flow, Cinema, Library) a 4:3 screenshot stood small in the middle between two empty fields.
     */
    const val SCENERY = 2f
    private fun share(maxCrop: Float) = if (maxCrop == SCENERY) 0.45f else maxCrop

    /**
     * The crop a picture may take in a room: a cover (box art - its title and logo run to its edges) [MAX_CROP]; a
     * backdrop / screenshot / fan art (scenery, nothing at its edges to lose) [SCENERY]. Pure.
     */
    fun maxCropFor(url: String?, cover: String?): Float = if (url != null && url == cover) MAX_CROP else SCENERY

    /** Where the crop is anchored: a picture taller than its room keeps its upper part (vertical bias -0.4). Pure. */
    fun cropBias(art: Float, room: Float): Float = if (art < room) -0.4f else 0f

    /**
     * 816 (owner 3 Dec: "preserve landscape covers whole inside small square tiles rather than aggressively cropping them; the
     * composition looks intentional and does not make the artwork unnecessarily small"): the shape (w / h) of the band a home
     * tile shows a picture in when a fill would cut more than [maxCrop]. The band spends the same crop budget a fill may (at most
     * [maxCrop] of the picture, its sides for a landscape picture, its foot for a portrait one) to grow towards the room, never
     * past it: a 16:9 cover in a square tile is a full-width band 67 % of the tile's height (whole: 56 %). Pure.
     */
    fun tileBand(art: Float, room: Float, maxCrop: Float = MAX_CROP): Float = when {
        art <= 0f || room <= 0f || !art.isFinite() || !room.isFinite() -> room
        art > room -> maxOf(room, art * (1f - share(maxCrop)))
        else -> minOf(room, art / (1f - share(maxCrop)))
    }
}

/**
 * 776 (owner 29 Nov, Smart Artwork Fallback): which tier a wide capsule shows for a game / app.
 *  A - its own landscape art (wide capsule, hero, an app's TV banner): as it is;
 *  B - its cover / screenshot adapted: cropped where little is lost ([SmartFill]), else whole over a soft copy of itself;
 *  C - an app with no picture: its own icon, sharp and at its own proportions, on a ground in its own colours (AppIconArt);
 *  D - nothing at all: a clean neutral plate (the layout prints the name).
 * Never stretched, never another game's picture. Pure.
 */
internal enum class ArtTier { A_LANDSCAPE, B_ADAPTED, C_STYLED, D_MINIMAL }

internal object ArtFallback {
    fun tier(landscape: Boolean, picture: Boolean, appIcon: Boolean): ArtTier = when {
        landscape -> ArtTier.A_LANDSCAPE
        picture -> ArtTier.B_ADAPTED
        appIcon -> ArtTier.C_STYLED
        else -> ArtTier.D_MINIMAL
    }

    /**
     * Whether a wide card ([banner]) shows its portrait cover whole over a soft copy instead of cropping it: Automatic, the card
     * draws the cover ([coverOnly]: no wide / hero art), and a crop of the cover ([art] w / h; 2:3 when not measured yet) to
     * the card ([room] w / h) would cut more than [SmartFill.MAX_CROP]. [capsuleLook]: the Capsule look did this before 776
     * (update 373) - Automatic keeps it; Crop to fill crops there too.
     */
    fun wholeInWide(style: com.shelf.launcher.data.Features.MissingArt, banner: Boolean, capsuleLook: Boolean, coverOnly: Boolean,
                    art: Float?, room: Float): Boolean {
        if (!coverOnly || style == com.shelf.launcher.data.Features.MissingArt.CROP) return false
        if (capsuleLook) return true
        // (777: As designed - the Cover look crops, as before 776.)
        if (style == com.shelf.launcher.data.Features.MissingArt.AS_DESIGNED) return false
        return banner && !SmartFill.fills(art ?: (2f / 3f), room)
    }

    /** 777: Missing wide artwork is Automatic (reads state). Every new 776/777 look is drawn only then. */
    fun automatic(): Boolean = com.shelf.launcher.data.Features.missingArt.state.value == com.shelf.launcher.data.Features.MissingArt.AUTOMATIC

    /** 853: Whole covers is on (reads state). */
    fun wholeCovers(): Boolean = com.shelf.launcher.data.Features.wholeCovers.state.value

    /** 853 (pure): the shape of the band a cover ([art] w / h, null: not measured yet) stands in on a card of shape [room]; null: it fills the card. */
    fun coverBand(on: Boolean, art: Float?, room: Float): Float? =
        if (!on || art == null || SmartFill.fills(art, room, WHOLE_CUT)) null else SmartFill.tileBand(art, room, EDGE)

    /**
     * What a whole cover may lose where its place is all but its shape (1 % a side), and in a band of its own: nothing. (867, D766, Flip 2:
     * it was 16 % and 5 % - titles are printed right to the edge, their first and last letters were trimmed.)
     */
    const val WHOLE_CUT = 0.02f

    /**
     * 872 (owner: no games of different sizes in a row): what a cover may lose to fill its square tile. A box a third wider than high (Super
     * Nintendo, Nintendo 64) fills it; a 16:9 picture still stands whole across it (816). (880, D846, Flip 2: an ordinary 2:3 cover loses a
     * third; at 0.3 it was left with a thin dark strip at each side.)
     */
    const val TILE_CUT = 0.34f
    /** What a cover may lose in a square tile (reads state); [whole]: with Whole covers on. */
    fun tileCut(whole: Float = SmartFill.MAX_CROP): Float = if (wholeCovers()) whole else TILE_CUT
    const val EDGE = 0f

    /**
     * 777 (owner: "expand the fallback to other relevant wide artwork slots"): a landscape slot ([room] w / h > 1.05) of any
     * layout drawing [url] that is the game's portrait cover ([cover]) - shown whole over its soft copy (SmartArt) instead of
     * cropped, with Automatic. Real scans, wide / hero art, screenshots and every other picture: as the layout draws them. Pure.
     */
    fun coverInWide(automatic: Boolean, url: Any?, cover: Any?, room: Float): Boolean =
        automatic && url != null && url == cover && room > 1.05f

    /** The pixel size an app icon is loaded at for a side of [px] px: the cache's 192, else 288 / 384 (never more). Pure. */
    fun iconPx(px: Float): Int = when {
        px <= 192f * 1.15f -> 192
        px <= 288f * 1.15f -> 288
        else -> 384
    }
}

/**
 * Batch 523: a picture's soft copy — decoded tiny (28 px) and scaled up, which blurs it for free on every Android version.
 * Used instead of Modifier.blur behind cards that move: a RenderEffect blur is redrawn on every frame of a scroll (KONKR).
 */
@Composable
internal fun rememberSoftArt(url: Any): ImageRequest {
    val context = LocalContext.current
    return remember(url, context) { ImageRequest.Builder(context).data(url).size(28, 28).memoryCacheKey("$url|soft28").allowHardware(true).build() }
}

@Composable
internal fun SmartArt(
    url: String?, contentDescription: String?, modifier: Modifier,
    /** What shows round a whole picture under its soft copy's dim (the style's well colour). */
    well: Color = Color.Black,
    /** The style's own request for [url] (backdrop / trimmed cover); default the shared style-art request. */
    request: Any? = null,
    /** The largest share a crop may cut ([SmartFill.maxCropFor]: less for a cover than for scenery). */
    maxCrop: Float = SmartFill.MAX_CROP,
    noArt: @Composable (Modifier) -> Unit = { m -> Box(m.background(well)) },
    /** 812: the picture failed to load (a tile then counts it as none - StyleArtFailed). */
    onError: () -> Unit = {},
    /** 816: a home tile - a picture that can't fill sits in a band ([SmartFill.tileBand]) across its soft copy, not at its bare fit. */
    tile: Boolean = false
) {
    // (816-art, RP Classic HW-34: a picture that failed to load left the black well on screen for good - Tiles' cover-only games.
    // A failed picture is no picture: the caller's own no-art look.)
    var failed by remember(url) { mutableStateOf(false) }
    if (url == null || failed) { noArt(modifier); return }
    val fail: () -> Unit = { failed = true; onError() }
    BoxWithConstraints(modifier) {
        val room = if (maxHeight.value > 0f && maxHeight.value.isFinite() && maxWidth.value.isFinite()) maxWidth / maxHeight else 0.72f
        var art by remember(url) { mutableStateOf(CoverAspects.rawOf(url)) }
        val req = request ?: rememberStyleArtRequest(url)
        val a = art
        val onSuccess: (coil.compose.AsyncImagePainter.State.Success) -> Unit = { s ->
            val sz = s.painter.intrinsicSize
            if (sz.width > 0f && sz.height > 0f && sz.width.isFinite() && sz.height.isFinite()) {
                CoverAspects.note(url, sz.width, sz.height); art = sz.width / sz.height
            }
        }
        if (a != null && SmartFill.fills(a, room, maxCrop)) {
            SlotImage(req, contentDescription, Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, SmartFill.cropBias(a, room)), onSuccess = onSuccess, onError = { fail() })
        } else {
            // (866: one calm colour of the picture's own instead of its blurred copy)
            Box(Modifier.fillMaxSize().background(well)); CoverToneGround(url)
            if (tile && a != null) {
                // (816: the band - as large as the crop budget lets it be, edge to edge on its long side; a hairline on each long edge
                // so it reads as set into the tile, not floating. A landscape picture loses only its sides, a portrait one its foot.)
                val band = SmartFill.tileBand(a, room, maxCrop)
                val across = band >= room
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Box((if (across) Modifier.fillMaxWidth() else Modifier.fillMaxHeight()).aspectRatio(band, matchHeightConstraintsFirst = !across)
                        .drawWithContent {
                            drawContent()
                            val rim = Color.White.copy(alpha = 0.14f); val k = 1.dp.toPx()
                            if (across) { drawRect(rim, size = androidx.compose.ui.geometry.Size(size.width, k)); drawRect(rim, androidx.compose.ui.geometry.Offset(0f, size.height - k), androidx.compose.ui.geometry.Size(size.width, k)) }
                            else { drawRect(rim, size = androidx.compose.ui.geometry.Size(k, size.height)); drawRect(rim, androidx.compose.ui.geometry.Offset(size.width - k, 0f), androidx.compose.ui.geometry.Size(k, size.height)) }
                        }) {
                        SlotImage(req, contentDescription, Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                            alignment = BiasAlignment(0f, if (across) 0f else -0.4f), onSuccess = onSuccess, onError = { fail() })
                    }
                }
            } else SlotImage(req, contentDescription, Modifier.fillMaxSize(), contentScale = ContentScale.Fit, alignment = Alignment.Center,
                onSuccess = onSuccess, onError = { fail() })
        }
    }
}

/**
 * 853, Whole covers: a cover on a card of another shape. Where filling the card would cut more than [SmartFill.MAX_CROP] of it, it stands in its
 * band ([SmartFill.tileBand]) across its own soft colours; else it fills the card exactly as before. One and the same picture either way, so
 * nothing loads or blinks again when its shape becomes known.
 */
@Composable
internal fun WholeCover(url: String, contentDescription: String?, request: Any?, modifier: Modifier = Modifier, onError: () -> Unit = {}) {
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val room = if (maxHeight.value > 0f && maxHeight.value.isFinite() && maxWidth.value.isFinite()) maxWidth / maxHeight else 0.72f
        val band = ArtFallback.coverBand(true, CoverAspects.rawOf(url), room)
        if (band != null) CoverToneGround(url)
        SlotImage(request, contentDescription, Modifier.coverBand(band, room).pixelArtwork(), contentScale = ContentScale.Crop,
            onSuccess = { s -> CoverAspects.note(url, s.painter.intrinsicSize.width, s.painter.intrinsicSize.height) }, onError = { onError() })
    }
}

/**
 * 855: a game's cover in a card of a layout's own (Airy, Night menu, File select, Pocket Quest, Cinema / Arctic posters): with
 * "Whole covers" ([WholeCover]) a square cover on a tall card keeps the sides of its title; off, it fills the card as before.
 */
@Composable
internal fun CoverOnCard(url: String, contentDescription: String?, request: Any?, modifier: Modifier = Modifier, alone: Boolean = false, onError: () -> Unit = {}) {
    if (alone || ArtFallback.wholeCovers()) WholeCover(url, contentDescription, request, modifier, onError)
    else SlotImage(request, contentDescription, modifier.fillMaxSize(), contentScale = ContentScale.Crop, onError = { onError() })
}

/**
 * 866 (owner, 28 Dec: "remove those blurred images behind the covers, square tiles etc"): the ground beside a picture that doesn't fill its
 * place - one calm dark colour taken from the picture ([CoverTone]), a touch lighter at the top. No picture of it, no blur. Fills its place;
 * [shown] is asked while drawing.
 */
@Composable
internal fun CoverToneGround(url: String, modifier: Modifier = Modifier, shown: () -> Boolean = { true }) {
    val context = LocalContext.current
    var tone by remember(url) { mutableStateOf(CoverTone.ready(url)) }
    if (tone == null) LaunchedEffect(url) { tone = CoverTone.load(context, url) }
    Spacer(modifier.fillMaxSize().drawBehind {
        val t = tone
        if (t != null && shown()) drawRect(Brush.verticalGradient(listOf(androidx.compose.ui.graphics.lerp(t, Color.White, 0.07f), androidx.compose.ui.graphics.lerp(t, Color.Black, 0.22f))))
    })
}

/** 866: one dark colour per picture, made once from eight by eight pixels of it. */
internal object CoverTone {
    private val made = android.util.LruCache<String, Color>(600)
    fun ready(url: String): Color? = made.get(url)

    suspend fun load(context: android.content.Context, url: String): Color? = ready(url) ?: run {
        val r = coil.Coil.imageLoader(context).execute(ImageRequest.Builder(context).data(url).size(8, 8).memoryCacheKey("$url|tone8").allowHardware(false).build())
        (r.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap?.let { b ->
            val px = IntArray(b.width * b.height); b.getPixels(px, 0, b.width, 0, 0, b.width, b.height)
            of(px).also { made.put(url, it) }
        }
    }

    /** The picture's leading hue (strong colours count more than greys), quiet and dark: white words, badges and the picture itself read on it. Pure. */
    fun of(px: IntArray): Color {
        var r = 0f; var g = 0f; var b = 0f; var n = 0f
        for (p in px) {
            if ((p ushr 24) < 128) continue
            val x = ((p shr 16) and 255) / 255f; val y = ((p shr 8) and 255) / 255f; val z = (p and 255) / 255f
            val hi = maxOf(x, y, z); val w = 0.12f + (hi - minOf(x, y, z))
            r += x * w; g += y * w; b += z * w; n += w
        }
        if (n <= 0f) return Color(0xFF24262B)
        r /= n; g /= n; b /= n
        val hi = maxOf(r, g, b).coerceAtLeast(0.001f); val lo = minOf(r, g, b)
        val sat = (hi - lo) / hi
        val keep = if (sat > MAX_SAT) MAX_SAT / sat else 1f
        val v = (hi * 0.42f).coerceIn(MIN_V, MAX_V) / hi
        fun c(x: Float) = ((hi - (hi - x) * keep) * v).coerceIn(0f, 1f)
        return Color(c(r), c(g), c(b))
    }

    const val MAX_SAT = 0.55f
    const val MIN_V = 0.13f
    const val MAX_V = 0.27f
}

/**
 * 866: a cover's tile takes the cover's own shape. Its place in the row stays as it is (nothing moves when the shape becomes known); the tile
 * in it - its rounding, frame, glow and badges, everything after this modifier - is as wide / high as the whole cover, standing on the place's
 * foot ([up]: 0 the top, 0.5 the middle, 1 the foot; [across]: 0 its start, 0.5 the middle). A cover the place would hardly cut fills it as before. [amount] 0..1: how much of it
 * applies, read while measuring (the Voltcap row's card opening into its wide picture). [url] null: nothing.
 */
internal fun Modifier.coverShape(url: String?, up: Float = 1f, across: Float = 0.5f, maxCrop: Float = ArtFallback.WHOLE_CUT, amount: () -> Float = { 1f }): Modifier =
    if (url == null) this else layout { m, c ->
        if (!c.hasFixedWidth || !c.hasFixedHeight) { val p = m.measure(c); layout(p.width, p.height) { p.place(0, 0) } }
        else {
            val s = CoverShape.size(c.maxWidth, c.maxHeight, CoverAspects.rawOf(url), maxCrop, amount())
            val p = m.measure(androidx.compose.ui.unit.Constraints.fixed(s[0], s[1]))
            layout(c.maxWidth, c.maxHeight) { p.place(((c.maxWidth - s[0]) * across).toInt(), ((c.maxHeight - s[1]) * up).toInt()) }
        }
    }

/** 866 (pure): the tile's size in a [w] x [h] place for a cover of shape [art] (w / h; null: not known yet). */
internal object CoverShape {
    fun size(w: Int, h: Int, art: Float?, maxCrop: Float, amount: Float = 1f): IntArray {
        if (w <= 0 || h <= 0 || art == null || amount <= 0f || SmartFill.fills(art, w / h.toFloat(), maxCrop)) return intArrayOf(w, h)
        val room = w / h.toFloat()
        val band = SmartFill.tileBand(art, room, ArtFallback.EDGE)
        val k = amount.coerceAtMost(1f)
        fun mix(full: Int, own: Float) = (full + (own - full) * k).let { kotlin.math.round(it).toInt() }.coerceIn(1, full)
        return if (band >= room) intArrayOf(w, mix(h, w / band)) else intArrayOf(mix(w, h * band), h)
    }
}

/** 866: [url] when its tile takes the cover's shape (reads state), else null: with Whole covers on, and (872) always where a cover stands [alone]. */
internal fun wholeShape(url: String?, alone: Boolean = false): String? = url?.takeIf { alone || ArtFallback.wholeCovers() }

/** 853: the place of a cover's [band] (w / h) in a card of shape [room]; null: the whole card. */
internal fun Modifier.coverBand(band: Float?, room: Float): Modifier =
    if (band == null) fillMaxSize() else (if (band >= room) fillMaxWidth() else fillMaxHeight()).aspectRatio(band, matchHeightConstraintsFirst = band < room)

/**
 * 779 (owner review of 778: "cover-only portrait artwork sometimes looks pasted into an unrelated wide card"; "narrow Channel
 * tiles look cramped with the current portrait-cover treatment"; "improve the presentation responsively rather than forcing
 * identical fallback artwork across every layout"): how a wide slot shows a game's portrait cover under Automatic.
 *  - PRESENTED: the slot has room to show the cover as an object - the whole cover, inset, with a soft shadow and a thin rim,
 *    on its own colours ([PresentedCover]);
 *  - CROP_TOP: a small or nearly square slot - the cover fills it, cropped, keeping its top (where its title and logo are);
 *    a little whole cover there was "cramped".
 * Pure.
 */
internal enum class WideCover { PRESENTED, CROP_TOP,
    /** 815 (D497): the cover already has the slot's shape (a landscape grid / capsule) - it fills the slot like the layout's own
     *  picture; presenting it would only shrink a picture that fits. */
    FILL }

internal object WideCoverRules {
    /** The smallest slot height (dp) that presents a whole cover (inset 84 %: a ~74 dp cover) ... */
    const val MIN_H_DP = 88f
    /** ... and how much wider than high it must be (a cover beside room for the name). */
    const val MIN_ASPECT = 1.45f

    fun mode(wDp: Float, hDp: Float): WideCover =
        if (hDp >= MIN_H_DP && hDp > 0f && wDp / hDp >= MIN_ASPECT) WideCover.PRESENTED else WideCover.CROP_TOP

    /**
     * 815 (D497, HW-34 on the KONKR: with the wide-art fixture Automatic shrank every 16:9 "cover" into a framed box on Arctic,
     * Resume, Hub, Spot, Hero tiles, Twin showcase and Cinema's backdrop): a cover whose own measured shape ([aspect], w / h; null =
     * not measured yet) fills the slot is drawn filling it, as As designed does - real art keeps its look. A landscape picture
     * (w >= h) is not box art: it may lose up to 45 % like any scenery (SmartFill.maxCropFor), a portrait / square cover up to
     * [SmartFill.MAX_CROP]. Only a cover that a fill would cut more (a portrait box in a wide slot) is presented / top-cropped. Pure.
     */
    fun mode(wDp: Float, hDp: Float, aspect: Float?): WideCover =
        if (aspect != null && wDp > 0f && hDp > 0f &&
            SmartFill.fills(aspect, wDp / hDp, if (aspect >= 1f) 0.45f else SmartFill.MAX_CROP)) WideCover.FILL else mode(wDp, hDp)

    /** 871 (D821, pure): [mode] on a home's wide tile with Whole covers on: every cover whole, square and landscape ones too; only one that has the tile's shape fills it. */
    fun whole(wDp: Float, hDp: Float, aspect: Float?): WideCover =
        if (aspect != null && wDp > 0f && hDp > 0f && SmartFill.fills(aspect, wDp / hDp, WHOLE_FILL)) WideCover.FILL else WideCover.PRESENTED
    private const val WHOLE_FILL = 0.08f

    /**
     * The presented cover's box in a [wDp] x [hDp] slot: (x, y, w, h) dp, at [bias] (-1 left .. 1 right), clear of the slot's
     * bottom [reserveBottom] share (a card's own buttons along its foot). Pure.
     */
    fun place(wDp: Float, hDp: Float, aspect: Float, bias: Float, reserveBottom: Float = 0f, most: Float = 0.5f): FloatArray {
        val a = aspect.takeIf { it.isFinite() && it > 0.2f } ?: (2f / 3f)
        val room = hDp * (1f - reserveBottom.coerceIn(0f, 0.5f))
        var h = room * (if (reserveBottom > 0f) 0.9f else 0.84f)
        var w = h * a
        if (w > wDp * most) { w = wDp * most; h = w / a }
        val x = (wDp - w) * ((bias.coerceIn(-1f, 1f) + 1f) / 2f)
        return floatArrayOf(x, (room - h) / 2f, w, h)
    }

    /**
     * 821 (D537, 4:3 screens): [place] under a full-bleed ground's status bar ([topDp]): a cover reaching into it (the clock and
     * battery stood on the case at 640 x 480 dp) is made to fit below; one already clear of it stands exactly as before. Pure.
     */
    fun placeBelow(wDp: Float, hDp: Float, aspect: Float, bias: Float, reserveBottom: Float, topDp: Float, most: Float = 0.5f): FloatArray {
        val b = place(wDp, hDp, aspect, bias, reserveBottom, most)
        val room = hDp * (1f - reserveBottom.coerceIn(0f, 0.5f)) - topDp
        if (b[1] >= topDp || room < hDp * 0.2f) return b
        val h = minOf(b[3], room * 0.96f)
        val w = b[2] * (h / b[3])
        return floatArrayOf((wDp - w) * ((bias.coerceIn(-1f, 1f) + 1f) / 2f), topDp + (room - h) / 2f, w, h)
    }
}

/**
 * 779: a portrait cover presented in a wide slot - the ground is the cover's own colours (its soft copy, dimmed, darker toward the
 * reading side), the cover itself whole and inset with a soft shadow, rounded corners and a thin light rim, so it reads as the
 * game's box laid on the card, not a picture pasted over a blur. [bias]: where it stands across the slot.
 */
@Composable
internal fun PresentedCover(
    url: String, contentDescription: String?, modifier: Modifier, bias: Float = 0f, request: Any? = null, onLoaded: () -> Unit = {},
    /** The slot's bottom share kept clear (the Voltcap row's wide card: its Play / star / more buttons). */
    reserveBottom: Float = 0f,
    /** 812: the cover failed to load (the screen saver moves on). */
    onError: () -> Unit = {},
    /** 812: false = the cover alone (the caller drew the soft ground under a larger area - the screen saver). */
    ground: Boolean = true,
    /** 821 (D537): the status bar's room over a full-bleed ground, kept clear. */
    topRoom: androidx.compose.ui.unit.Dp = 0.dp,
    /** 871: how much of the slot's width a landscape cover may take (a home's tile holds nothing beside it). */
    most: Float = 0.5f
) {
    BoxWithConstraints(modifier.clipToBounds()) {
        var aspect by remember(url) { mutableStateOf(CoverAspects.rawOf(url)) }
        val req = request ?: rememberStyleArtRequest(url)
        if (ground) CoverGround(url, bias)
        val box = WideCoverRules.placeBelow(maxWidth.value, maxHeight.value, aspect ?: (2f / 3f), bias, reserveBottom, topRoom.value, most)
        val shape = androidx.compose.foundation.shape.RoundedCornerShape(3.dp)
        Box(
            Modifier.offset(box[0].dp, box[1].dp).size(box[2].dp, box[3].dp)
                .shadow(10.dp, shape, clip = false)
                .clip(shape)
                .border(0.75.dp, Color.White.copy(alpha = 0.24f), shape)
        ) {
            SlotImage(req, contentDescription, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, onSuccess = { st ->
                val sz = st.painter.intrinsicSize
                if (sz.width > 0f && sz.height > 0f && sz.width.isFinite() && sz.height.isFinite()) {
                    CoverAspects.note(url, sz.width, sz.height); aspect = sz.width / sz.height
                }
                onLoaded()
            }, onError = { onError() })
        }
    }
}

/** 779 / 812: a cover's own soft colours as a ground (its tiny decode scaled up, dimmed), darker on the reading side (away from [bias]). */
@Composable
internal fun CoverGround(url: String, bias: Float) {
    CoverToneGround(url)
    // the reading side darker, the cover's side left in its colour
    Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(
        if (bias >= 0f) listOf(Color.Black.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.2f))
        else listOf(Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.45f)))))
}

/** 779: a wide slot's cover under Automatic - presented where there is room, else cropped keeping its top (WideCoverRules). */
@Composable
internal fun CoverInWideSlot(url: String, contentDescription: String?, modifier: Modifier, request: Any? = null, bias: Float = 0f, reserveBottom: Float = 0f,
    topRoom: androidx.compose.ui.unit.Dp = 0.dp,
    /** 871: a home's tile, not a full-bleed ground: with Whole covers on every cover stands whole in it. */
    tile: Boolean = false) {
    BoxWithConstraints(modifier) {
        // (815, D497: the cover's own shape, once any surface has decoded it - CoverAspects is snapshot state, PresentedCover notes it.
        // A landscape cover fills the whole slot - its shape is judged against the slot, not the room left over the card's buttons.)
        val aspect = CoverAspects.rawOf(url)
        val whole = tile && ArtFallback.wholeCovers()
        when (if (whole) WideCoverRules.whole(maxWidth.value, maxHeight.value, aspect) else WideCoverRules.mode(maxWidth.value, maxHeight.value, aspect).takeIf { it == WideCover.FILL }
            ?: WideCoverRules.mode(maxWidth.value, maxHeight.value * (1f - reserveBottom.coerceIn(0f, 0.5f)))) {
            WideCover.PRESENTED -> PresentedCover(url, contentDescription, Modifier.fillMaxSize(), bias, request, reserveBottom = reserveBottom, topRoom = topRoom, most = if (whole) 0.9f else 0.5f,
                onError = { StyleArtFailed.note(url) }) // (884, D868: a cover-only wide tile stayed empty)
            WideCover.CROP_TOP, WideCover.FILL -> SlotImage(request ?: rememberStyleArtRequest(url), contentDescription, Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop, alignment = Alignment.Center, onError = { StyleArtFailed.note(url) })
        }
    }
}

/**
 * 811 (owner 2 Dec: "handle entries without proper cover art much better ... wide capsules, hero cards, banners ... avoid stretched
 * icons, empty placeholders and weak generic blocks"; reuse 776-780): ONE tile for the layouts that drew their own art or a flat box
 * with the name (Cinema, Arctic ...). With Missing wide artwork › Automatic: the slot's own picture ([own], cropped as before), else -
 * in a wide slot - the cover presented (CoverInWideSlot, 779), else the cover cropped (a portrait slot), else an app's styled card /
 * icon (StyledAppCapsule / AppIconArt, at real resolution), else the console's plate with the name ([title]; MissingArtPlate, 779).
 * As designed: [asDesigned] - the layout's own drawing, pixel-identical. A picture that fails to load counts as none (StyleArtFailed).
 * Nothing is computed per frame: requests are remembered, the plate's tones and an app's colour field are cached.
 */
@Composable
internal fun SmartTileArt(
    g: com.shelf.launcher.data.Game, own: String?, cover: String?, wide: Boolean, title: String?, modifier: Modifier,
    asDesigned: @Composable () -> Unit
) {
    if (!ArtFallback.automatic()) { asDesigned(); return }
    val pic = own?.takeUnless { StyleArtFailed.has(it) }
    val cov = cover?.takeUnless { StyleArtFailed.has(it) }
    Box(modifier) {
        when (smartTileChoice(pic != null, pic != null && pic == cov, cov != null, wide, g.sourceType == com.shelf.launcher.data.SourceType.APP)) {
            // (real art: the layout's own drawing, exactly - never a different request or filter for a picture the game has)
            SmartTile.OWN -> asDesigned()
            SmartTile.COVER_PRESENTED -> CoverInWideSlot(cov!!, title, Modifier.fillMaxSize(), request = rememberStyleArtRequest(cov, trim = true), tile = true)
            // (812: a tile whose shape would cut the cover by more than 16 % (a square) shows it whole over its soft copy - SmartArt)
            SmartTile.COVER_CROPPED -> SmartArt(cov!!, title, Modifier.fillMaxSize().pixelArtwork(), request = rememberStyleArtRequest(cov, trim = true),
                onError = { StyleArtFailed.note(cov) }, tile = true)
            SmartTile.APP -> if (wide) StyledAppCapsule(g.packageName, Modifier.fillMaxSize(), title = title)
                else AppArtScene(g.packageName, Modifier.fillMaxSize(), title = title)
            // (867, D774, Flip 2: "Poken" - the plate's name has half the width, beside the console. A tall card: the console over / under the whole name.)
            SmartTile.PLATE -> if (!wide) NoArtCover(g, title, lane = null, badge = false) else MissingArtPlate(g.platform, g.hue, Modifier.fillMaxSize(), title = title, logo = true)
        }
    }
}

/** 811: what [SmartTileArt] draws. */
internal enum class SmartTile { OWN, COVER_PRESENTED, COVER_CROPPED, APP, PLATE }

/**
 * 811 (pure): [SmartTileArt]'s choice. The slot's own picture first - except a wide slot whose "own" picture is only the cover
 * ([ownIsCover]): that cover is presented, never cut to a band. Real art, wide / hero art and overrides come through [own] untouched.
 */
internal fun smartTileChoice(own: Boolean, ownIsCover: Boolean, cover: Boolean, wide: Boolean, app: Boolean): SmartTile = when {
    own && !(wide && ownIsCover) -> SmartTile.OWN
    wide && cover -> SmartTile.COVER_PRESENTED
    cover -> SmartTile.COVER_CROPPED
    app -> SmartTile.APP
    else -> SmartTile.PLATE
}

/**
 * 811: a full-bleed ground (a game window's banner, Magazine's cover page, Twin showcase's top screen) with Automatic: no picture ->
 * the game's own artless backdrop (an app's icon colour field, a console game's plate - HeroArtlessBackdrop, 780) instead of a flat
 * hue; only the cover in a wide ground ([wideGround]) -> the cover presented over its soft copy instead of a crop through its printed
 * title. Otherwise, and always under As designed: [asDesigned].
 */
@Composable
internal fun SmartBackdrop(
    g: com.shelf.launcher.data.Game, url: String?, cover: String?, wideGround: Boolean, modifier: Modifier,
    /** 812: where a presented cover stands across (-1 left .. 1 right; the reading side is the other). */
    bias: Float = 0f,
    /** 812: the ground's bottom share kept clear (the card's own name and buttons along its foot). */
    reserveBottom: Float = 0f,
    /** 812: an app gets its whole icon scene (AppArtScene) and a console game its plate with the console's logo - for grounds
     *  nothing else on screen shows the icon / names the console (the Dashboard card, the details banner). */
    scene: Boolean = false,
    asDesigned: @Composable () -> Unit
) {
    if (!ArtFallback.automatic()) { asDesigned(); return }
    val u = url?.takeUnless { StyleArtFailed.has(it) }
    when {
        u == null -> HeroArtlessBackdrop(g, modifier, scene = scene, reserveBottom = reserveBottom, logo = scene)
        wideGround && u == cover -> CoverInWideSlot(u, null, modifier, request = rememberStyleArtRequest(u, trim = true), bias = bias, reserveBottom = reserveBottom)
        else -> asDesigned()
    }
}

/**
 * 812 (owner 2 Dec: "for cover-only games, preserve the complete cover and use a tasteful matching background instead of aggressively
 * cropping or stretching it"; the doc's "cover-only hero grounds"): a full-bleed hero ground (Cinema's billboard, Arctic's fanart, the
 * Dashboard's Now playing card) under Automatic -
 *  - only the cover: presented whole at [bias] (the side away from the words) over its own soft colours, clear of the ground's
 *    bottom [reserveBottom] share (CoverInWideSlot / PresentedCover) - it was cropped edge to edge through its printed title;
 *  - no picture: the game's own ground - an app's icon scene (AppArtScene), a console game's plate - and [held] over it (a picture
 *    that loads later still fades in);
 *  - otherwise, and always under As designed: [held] (the layout's own held picture, pixel-identical).
 */
@Composable
internal fun SmartHeroGround(
    g: com.shelf.launcher.data.Game, backdrop: String?, cover: String?, modifier: Modifier,
    bias: Float = 0.7f, reserveBottom: Float = 0f, topRoom: androidx.compose.ui.unit.Dp = 0.dp,
    /** 829: the same for a game with no picture at all (its console), where the name may take two lines. */
    artlessReserve: Float = reserveBottom,
    /** 832: how wide the console may be there (Arctic's story reaches past the middle and ran over it). */
    artlessWidth: Float = 0.4f, held: @Composable () -> Unit
) {
    if (!ArtFallback.automatic()) { held(); return }
    val u = backdrop?.takeUnless { StyleArtFailed.has(it) }
    if (u != null && u == cover) CoverInWideSlot(u, null, modifier, request = rememberStyleArtRequest(u, trim = true), bias = bias, reserveBottom = reserveBottom, topRoom = topRoom)
    else HeldGround(g.takeIf { u == null }, u, g, { own -> // (890, D886: the ground stays until the picture stands over it)
        HeroArtlessBackdrop(own, modifier, scene = true, reserveBottom = if (own.sourceType == com.shelf.launcher.data.SourceType.APP) reserveBottom else artlessReserve, logoWidth = artlessWidth)
    }, held)
}
