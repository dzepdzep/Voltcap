package com.shelf.launcher.ui

import kotlin.math.roundToInt
import androidx.compose.ui.layout.layout
import android.content.Context
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Apps
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.withContext

/**
 * An installed app's own launcher icon (and Android TV banner, where the app
 * has one) as art, for apps SteamGridDB knows nothing about. Loaded off the
 * main thread and kept in a small in-memory cache — the package manager is
 * the source of truth, so nothing is written to disk.
 */
/** Update 371: [symbol] the one-colour picture, null when none is fit; [trueMono] it is the app's own monochrome icon; [original] its full-colour icon. */
internal class IconCandidate(val symbol: ImageBitmap?, val trueMono: Boolean, val original: ImageBitmap, val monogram: ImageBitmap? = null)

internal object AppIconCache {
    private val icons = LruCache<String, ImageBitmap>(96)
    private val banners = LruCache<String, ImageBitmap>(32)
    private val noBanner = HashSet<String>()
    /** Update 319: one-colour icons (picture, and whether it's the app's own monochrome icon) — [loadMono]. */
    private val monos = LruCache<String, IconCandidate>(64)
    /** Update 371: baked one-colour icons by look, colour and package, so a tile re-showing keeps the same picture. */
    private val tinted = LruCache<String, ImageBitmap>(96)
    /** 776: icons drawn big (a wide capsule / hero card: up to 160 dp, 400+ px on a handheld) at 288 / 384 px - the 192 px
     *  copy blown up was soft. Few at a time on screen, so a small cache (12 x at most 590 KB). */
    private val large = LruCache<String, ImageBitmap>(12)

    /** Bumped when a package changes, so icons already on screen reload. */
    var version by mutableIntStateOf(0)
        private set

    /** An app was updated or reinstalled: forget its icon and banner. */
    fun invalidate(pkg: String) {
        icons.remove(pkg)
        banners.remove(pkg)
        monos.remove(pkg)
        tinted.evictAll()
        large.snapshot().keys.filter { it.startsWith("$pkg@") }.forEach { large.remove(it) }
        synchronized(noBanner) { noBanner -= pkg }
        version++
    }

    fun cachedIcon(pkg: String): ImageBitmap? = icons.get(pkg)
    fun cachedLarge(pkg: String, px: Int): ImageBitmap? = large.get("$pkg@$px")
    /** 776: [pkg]'s icon at [px] (an adaptive / vector icon is drawn at that size - sharp; a bitmap one at most its own). */
    fun loadLarge(context: Context, pkg: String, px: Int): ImageBitmap? = runCatching {
        context.packageManager.getApplicationIcon(pkg).toBitmap(px, px).asImageBitmap()
    }.getOrNull()?.also { large.put("$pkg@$px", it) }
    fun cachedBanner(pkg: String): ImageBitmap? = banners.get(pkg)
    fun knownToHaveNoBanner(pkg: String): Boolean = synchronized(noBanner) { pkg in noBanner }

    fun loadIcon(context: Context, pkg: String): ImageBitmap? = runCatching {
        // 192px is sharp on a banner card without holding big bitmaps for
        // every app in the library.
        val d = context.packageManager.getApplicationIcon(pkg)
        // (779: a plain bitmap icon's own size - a 48 px legacy icon blown up to 400 px is a blur; adaptive / vector icons scale.)
        if (d is android.graphics.drawable.BitmapDrawable) d.bitmap?.let { b -> nativePx[pkg] = maxOf(b.width, b.height) } else nativePx.remove(pkg)
        d.toBitmap(192, 192).asImageBitmap()
    }.getOrNull()?.also { icons.put(pkg, it) }

    /** 779: a bitmap icon's own pixel size (null: adaptive / vector, scales to any size). */
    private val nativePx = java.util.concurrent.ConcurrentHashMap<String, Int>()
    fun nativeIconPx(pkg: String): Int? = nativePx[pkg]

    fun cachedMono(pkg: String): IconCandidate? = monos.get(pkg)

    fun tintedOf(key: String, make: () -> ImageBitmap): ImageBitmap = tinted.get(key) ?: make().also { tinted.put(key, it) }

    /**
     * Update 319 / 371: [pkg]'s one-colour candidate: the app's own monochrome icon (Android 13+) when it is fit, else its
     * adaptive foreground alone (no background plate) when that is fit, else a plain icon when it is fit; [IconCandidate.symbol]
     * is null when none is ([com.shelf.launcher.data.IconQuality]) and the original icon is shown. The original is loaded with
     * it (and shared with [loadIcon]'s cache), so falling back never waits for a second load. The visible middle of the
     * layer, at 192 px.
     */
    fun loadMono(context: Context, pkg: String): IconCandidate? = runCatching {
        val d = context.packageManager.getApplicationIcon(pkg)
        val size = 192
        val original = icons.get(pkg) ?: d.toBitmap(size, size).asImageBitmap().also { icons.put(pkg, it) }
        fun fit(bmp: android.graphics.Bitmap, trueMono: Boolean): Boolean {
            val px = IntArray(size * size)
            bmp.getPixels(px, 0, size, 0, 0, size, size)
            return com.shelf.launcher.data.IconQuality.assess(px, size, size, trueMono).usable
        }
        var symbol: ImageBitmap? = null
        var trueMono = false
        if (android.os.Build.VERSION.SDK_INT >= 26 && d is android.graphics.drawable.AdaptiveIconDrawable) {
            val mono = if (android.os.Build.VERSION.SDK_INT >= 33) d.monochrome else null
            for ((layer, isMono) in listOf(mono to true, d.foreground to false)) {
                if (layer == null) continue
                // An adaptive layer is 108 units across, of which the middle 72 show.
                val full = size * 3 / 2
                val out = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
                val c = android.graphics.Canvas(out)
                c.translate(-(full - size) / 2f, -(full - size) / 2f)
                layer.setBounds(0, 0, full, full)
                layer.draw(c)
                if (fit(out, isMono)) { symbol = out.asImageBitmap(); trueMono = isMono; break }
            }
        } else if (fit(original.asAndroidBitmap(), false)) symbol = original
        // Update 373: nothing fit yet (a flat coloured plate with a mark on it): take the mark off its background.
        if (symbol == null) {
            val px = IntArray(size * size)
            original.asAndroidBitmap().getPixels(px, 0, size, 0, 0, size, size)
            com.shelf.launcher.data.IconQuality.extractSymbol(px, size, size)?.let {
                val out = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
                out.setPixels(it, 0, size, 0, 0, size, size)
                symbol = out.asImageBitmap()
            }
        }
        // Last automatic fallback: the app's initials in a ring (only built when needed).
        val mono = if (symbol == null) makeMonogram(runCatching { context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg), size) else null
        IconCandidate(symbol, trueMono, original, mono)
    }.getOrNull()?.also { monos.put(pkg, it) }

    /** Update 373: [label]'s initials, white on transparent inside a ring (baked in the accent where it is shown). */
    private fun makeMonogram(label: String, size: Int): ImageBitmap {
        val out = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(out)
        val ring = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE; style = android.graphics.Paint.Style.STROKE; strokeWidth = size * 0.055f
        }
        c.drawCircle(size / 2f, size / 2f, size * 0.38f, ring)
        val text = com.shelf.launcher.data.IconQuality.monogram(label)
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE; typeface = android.graphics.Typeface.DEFAULT_BOLD; textAlign = android.graphics.Paint.Align.CENTER
            textSize = size * 0.34f
        }
        // Fit inside the ring.
        val maxW = size * 0.46f
        val w = p.measureText(text)
        if (w > maxW) p.textSize = p.textSize * maxW / w
        val fm = p.fontMetrics
        c.drawText(text, size / 2f, size / 2f - (fm.ascent + fm.descent) / 2f, p)
        return out.asImageBitmap()
    }

    fun loadBanner(context: Context, pkg: String): ImageBitmap? {
        val drawable = runCatching { context.packageManager.getApplicationBanner(pkg) }.getOrNull()
        if (drawable == null) {
            synchronized(noBanner) { noBanner += pkg }
            return null
        }
        // (776: at the banner's own size up to 640 x 360 - a TV banner is 320 x 180 dp, so 640 px wide at xhdpi; read at 320 it was
        // soft on a wide capsule.)
        val w = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceIn(320, 640) ?: 320
        return runCatching { drawable.toBitmap(w, w * 9 / 16).asImageBitmap() }.getOrNull()
            ?.also { banners.put(pkg, it) }
    }
}

/**
 * An app's icon in its own colours: the main app drawer, lists, notifications and every home layout. (Update 371: it no longer
 * follows the second screen dock's icon style or Features.secondDockMono; the themed looks are [rememberThemedAppIcon].)
 */
@Composable
internal fun rememberAppIcon(packageName: String?): ImageBitmap? {
    com.shelf.launcher.Breadcrumbs.mark("rememberAppIcon")
    return rememberOwnAppIcon(packageName)
}

/** Update 371: the surfaces that can draw an app's icon in the theme's colour. */
internal enum class IconSurface { SHORTCUTS, SECOND_DOCK }

/**
 * Update 371: [packageName]'s icon for a themed [surface], decided once per package, icon version, look and accent before it
 * shows: the one-colour symbol baked in the accent when the app has a fit one (IconQuality), else the original icon. Null
 * only while the app's icon is still loading: callers reserve the space and show nothing meanwhile (never another app's
 * icon, never a full-colour frame that then turns one-colour). Baked, so no colour filter belongs on the Image.
 */
@Composable
internal fun rememberThemedAppIcon(packageName: String?, surface: IconSurface): ImageBitmap? {
    val f = com.shelf.launcher.data.Features
    val themed = if (surface == IconSurface.SHORTCUTS) f.shortcutThemedIcons.state.value else f.secondDockMono.state.value
    val effective = themedStyle(surface == IconSurface.SHORTCUTS, com.shelf.launcher.data.IconStyles.hasOwn(packageName), com.shelf.launcher.data.IconStyles.of(packageName))
    if (!themed || effective == com.shelf.launcher.data.Features.MonoIconStyle.ORIGINAL) return rememberOwnAppIcon(packageName)
    val tint = rememberSettledAccent()
    val cand = rememberIconCandidate(packageName) ?: return null
    val look = com.shelf.launcher.data.IconQuality.look(true, effective, cand.symbol != null, cand.trueMono)
    var symbol = cand.symbol
    var bakeLook = look
    // Update 373: L1 shortcuts are always in the accent: with no fit symbol, the app's initials in a ring (never its full-colour icon).
    if (symbol == null && surface == IconSurface.SHORTCUTS && cand.monogram != null) {
        symbol = cand.monogram
        bakeLook = com.shelf.launcher.data.IconQuality.Look.SOLID
    }
    if (bakeLook == com.shelf.launcher.data.IconQuality.Look.ORIGINAL || symbol == null) return cand.original
    val argb = android.graphics.Color.argb((tint.alpha * 255).toInt(), (tint.red * 255).toInt(), (tint.green * 255).toInt(), (tint.blue * 255).toInt())
    val key = "${surface.name}|${bakeLook.name}|$argb|$packageName"
    val src = symbol
    return androidx.compose.runtime.remember(key, cand) {
        AppIconCache.tintedOf(key) { tintedIcon(src, bakeLook, tint, surface == IconSurface.SHORTCUTS) }
    }
}

/**
 * The style a themed surface applies: the dock follows the app's own or the global style; L1 shortcuts have no global style,
 * only an app's own "own colours" choice opts it out. (Pure, unit tested.)
 */
internal fun themedStyle(shortcuts: Boolean, hasOwn: Boolean, style: com.shelf.launcher.data.Features.MonoIconStyle): com.shelf.launcher.data.Features.MonoIconStyle =
    if (!shortcuts) style
    else if (hasOwn && style == com.shelf.launcher.data.Features.MonoIconStyle.ORIGINAL) style
    else com.shelf.launcher.data.Features.MonoIconStyle.DETAIL

/**
 * Update 372: the accent a baked icon is tinted with, once the colours have stopped moving. The accent glides every frame
 * while the theme follows the game's art; reading it in composition re-composed the icon's caller ~100x/s and baked (and
 * cached) a new bitmap for every frame of the glide (static check THEME-COMPOSE). Now the live colour is watched outside
 * composition and the icon is baked again once, [SETTLE_MS] after it stops; until then the last tint stays (no flash).
 */
@OptIn(kotlinx.coroutines.FlowPreview::class)
@Composable
private fun rememberSettledAccent(): Color {
    val live = com.shelf.launcher.ui.theme.ShelfTheme.live
    return produceState(live.value.accent, live) {
        androidx.compose.runtime.snapshotFlow { live.value.accent }
            .debounce(SETTLE_MS)
            .collect { value = it }
    }.value
}

private const val SETTLE_MS = 250L

/** The candidate of [packageName], kept with its package: another app's candidate is never returned for a frame. */
@Composable
private fun rememberIconCandidate(packageName: String?): IconCandidate? {
    val context = LocalContext.current
    val st = produceState<Pair<String?, IconCandidate?>>(packageName to packageName?.let { AppIconCache.cachedMono(it) }, packageName, AppIconCache.version) {
        if (packageName == null) { value = null to null; return@produceState }
        AppIconCache.cachedMono(packageName)?.let { value = packageName to it; return@produceState }
        value = packageName to withContext(Dispatchers.IO) { AppIconCache.loadMono(context, packageName) }
    }.value
    return if (st.first == packageName) st.second else packageName?.let { AppIconCache.cachedMono(it) }
}

/**
 * Update 325: [packageName]'s own icon in its own colours, whatever the icon style — for an app's art printed on a
 * cartridge, disc or case (coverOrAppIcon). (Toni: "some apps keep glitching with their picture on the cartridge — the
 * normal colour, then another colour, then only text": the label wore the one-colour icon in the accent, which follows
 * the game you're on, so every app's cartridge was drawn again in a new colour at each step.)
 */
@Composable
internal fun rememberOwnAppIcon(packageName: String?): ImageBitmap? {
    val context = LocalContext.current
    // Update 151: the icon is kept with the package it belongs to. produceState keeps its value across key changes, so for
    // the first frame after the package changed (a slot moving on to another app) it still held the LAST app's icon —
    // a wrong icon flashing before the right one. Now that frame shows this app's cached icon, or nothing.
    val st = produceState<Pair<String?, ImageBitmap?>>(initialValue = packageName to packageName?.let { AppIconCache.cachedIcon(it) }, packageName, AppIconCache.version) {
        if (packageName == null) { value = null to null; return@produceState }
        AppIconCache.cachedIcon(packageName)?.let { value = packageName to it; return@produceState }
        value = packageName to null
        value = packageName to withContext(Dispatchers.IO) { AppIconCache.loadIcon(context, packageName) }
    }.value
    return if (st.first == packageName) st.second else packageName?.let { AppIconCache.cachedIcon(it) }
}

/**
 * 776: [small] (the 192 px icon) or, where it is drawn at [px] px and that is clearly bigger, the same icon loaded at that size
 * (ArtFallback.iconPx) - the small one shows until the big one is there, never nothing.
 */
@Composable
internal fun rememberSharpAppIcon(packageName: String?, small: ImageBitmap?, px: Float): ImageBitmap? {
    val want = ArtFallback.iconPx(px)
    if (packageName == null || want <= 192) return small
    val context = LocalContext.current
    val st = produceState(packageName to AppIconCache.cachedLarge(packageName, want), packageName, want, AppIconCache.version) {
        AppIconCache.cachedLarge(packageName, want)?.let { value = packageName to it; return@produceState }
        value = packageName to withContext(Dispatchers.IO) { AppIconCache.loadLarge(context, packageName, want) }
    }.value
    return (if (st.first == packageName) st.second else null) ?: small
}

@Composable
internal fun rememberAppBanner(packageName: String?): ImageBitmap? {
    com.shelf.launcher.Breadcrumbs.mark("rememberAppBanner")
    val context = LocalContext.current
    // Update 151: kept with its package, like rememberAppIcon (never the last app's banner for a frame).
    val st = produceState<Pair<String?, ImageBitmap?>>(initialValue = packageName to packageName?.let { AppIconCache.cachedBanner(it) }, packageName, AppIconCache.version) {
        if (packageName == null || AppIconCache.knownToHaveNoBanner(packageName)) { value = packageName to null; return@produceState }
        AppIconCache.cachedBanner(packageName)?.let { value = packageName to it; return@produceState }
        value = packageName to null
        value = packageName to withContext(Dispatchers.IO) { AppIconCache.loadBanner(context, packageName) }
    }.value
    return if (st.first == packageName) st.second else packageName?.let { AppIconCache.cachedBanner(it) }
}

/**
 * Card art built from an app's icon: a blurred, enlarged copy of the icon as
 * the backdrop (so each app gets its own colours) with the crisp icon on top.
 * On the wide focused card, an Android TV banner is used instead if the app
 * ships one, and the icon sits to the right so it doesn't collide with the
 * title text on the left.
 */
/**
 * Update 372: an app's own icon alone, at the size it is given: for small icon cells (the second-screen app grid, the
 * dock's own-colours mode). [AppIconArt] is card art (a blurred copy of the icon, a dark gradient, the icon at 60 %), which
 * made a small icon a dim square with a halo. Nothing is drawn until the icon is there (the slot keeps its size).
 */
@Composable
internal fun PlainAppIcon(packageName: String?, modifier: Modifier = Modifier) {
    val icon = rememberOwnAppIcon(packageName)
    if (icon != null) Image(icon, null, contentScale = ContentScale.Fit, modifier = modifier) else Box(modifier)
}

@Composable
internal fun AppIconArt(
    packageName: String?,
    wide: Boolean,
    modifier: Modifier = Modifier,
    /** 777: the name, drawn on the styled capsule's calm side - only where the layout doesn't print it already. */
    title: String? = null
) {
    com.shelf.launcher.Breadcrumbs.mark("AppIconArt")
    // (777, owner: "genuinely attractive icon-only wide cards" - Missing wide artwork › Automatic. As designed: below, unchanged.)
    // (812, owner: "adapt the composition to ... portrait tiles, square cards, banners" - every shape under Automatic: AppArtScene.)
    if (!ArtFallback.automatic()) AppIconArtAsDesigned(packageName, wide, modifier)
    else if (wide) StyledAppCapsule(packageName, modifier, title)
    else AppArtScene(packageName, modifier, title)
}

@Composable
private fun AppIconArtAsDesigned(packageName: String?, wide: Boolean, modifier: Modifier) {
    // (Update 371: always the app's own art: the home layouts and second screen cards never take the dock's icon style.)
    val icon = rememberOwnAppIcon(packageName)
    val banner = if (wide) rememberAppBanner(packageName) else null

    // Plain if / else on purpose: an early `return@Box` inside Box (an inline
    // composable) corrupts Compose's internal bookkeeping on this compiler
    // version and crashes the next redraw — which is exactly what happened.
    Box(modifier) {
        if (banner != null) {
            Image(banner, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else if (icon != null) {
            // (Batch 523, owner - DroidDeck / PXPlay: "enormous blurry app-icon backgrounds or tiny icons floating in empty
            // rectangles". Smart App Artwork: a restrained two-tone ground in the icon's own colour (measured once per app and
            // kept - AppArtTones - in a range where white titles over it stay readable), a soft light behind the icon, and
            // the icon itself at its own proportions - big enough to read on a small tile, never blown up into a blur.
            // Wide capsules and big hero cards: the icon sits on the right third, balanced by two faint rings drawn round it
            // (one draw, no blur, no animation) instead of a bigger icon. No name drawn here: the layouts print it already.
            // Real banners / art win.)
            val tones = AppArtTones.of(packageName, icon)
            val top = Color(tones.first); val bottom = Color(tones.second)
            Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(top, bottom))))
            // (776: clipped to the card - the rings round the icon ran past its edges where a layout doesn't clip its cards.)
            BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()) {
                val side = appArtIconSide(maxWidth.value, maxHeight.value, wide).dp
                val hero = wide || maxHeight > 220.dp
                val center = if (wide) Alignment.CenterEnd else Alignment.Center
                val endPad = if (wide) maxWidth * 0.12f else 0.dp
                if (hero) androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                    // (The rings' centre = the icon's centre.)
                    val cx = if (wide) size.width - endPad.toPx() - side.toPx() / 2f else size.width / 2f
                    val c = androidx.compose.ui.geometry.Offset(cx, size.height / 2f)
                    val r = side.toPx()
                    drawCircle(Color.White.copy(alpha = 0.05f), r * 1.35f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(r * 0.06f))
                    drawCircle(Color.White.copy(alpha = 0.035f), r * 2.05f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(r * 0.04f))
                    // A soft sheen from the top left, so the empty side reads as lit space, not a blank band.
                    drawRect(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.06f), Color.Transparent), androidx.compose.ui.geometry.Offset.Zero,
                        androidx.compose.ui.geometry.Offset(size.width * 0.6f, size.height)))
                }
                Box(
                    Modifier.align(center).offset(x = if (wide) -(endPad - side * 0.45f) else 0.dp).size(side * 1.9f)
                        .background(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.16f), Color.Transparent)))
                )
                // (776 / 777: sharp at the size it is drawn - ArtFallback.iconPx - with Missing wide artwork › Automatic only.)
                val sharp = if (ArtFallback.automatic()) rememberSharpAppIcon(packageName, icon, with(androidx.compose.ui.platform.LocalDensity.current) { side.toPx() }) else icon
                Image(
                    sharp ?: icon, null, contentScale = ContentScale.Fit, filterQuality = androidx.compose.ui.graphics.FilterQuality.High,
                    modifier = Modifier
                        .align(center)
                        .padding(end = endPad)
                        .size(side)
                        .clip(RoundedCornerShape(side * 0.22f))
                )
            }
        } else if (packageName != null) {
            // (Batch 523: no readable icon at all - a clean neutral plate with the apps glyph, never an empty rectangle.)
            Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF39404C), Color(0xFF1C2028)))), contentAlignment = Alignment.Center) {
                androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.Apps, null, tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxSize(0.34f))
            }
        }
    }
}

/**
 * Batch 523 (Smart App Artwork): the ground's two tones from an icon's average colour [argb]: its hue, saturation kept
 * between 0.22 and 0.62 (no neon, no grey mud), the top at 0.34-0.44 brightness, the bottom darker - white text stays
 * readable on both. Pure.
 */
internal fun appArtTones(argb: Int): Pair<Int, Int> {
    val hsv = FloatArray(3)
    val r = (argb shr 16) and 255; val g = (argb shr 8) and 255; val b = argb and 255
    val max = maxOf(r, g, b) / 255f; val min = minOf(r, g, b) / 255f; val d = max - min
    hsv[2] = max
    hsv[1] = if (max == 0f) 0f else d / max
    hsv[0] = when {
        d == 0f -> 0f
        max == r / 255f -> 60f * (((g - b) / 255f / d) % 6f)
        max == g / 255f -> 60f * (((b - r) / 255f / d) + 2f)
        else -> 60f * (((r - g) / 255f / d) + 4f)
    }.let { if (it < 0f) it + 360f else it }
    val sat = if (hsv[1] < 0.08f) hsv[1] else hsv[1].coerceIn(0.22f, 0.62f)
    val v = hsv[2].coerceIn(0.34f, 0.44f)
    return hsvToArgb(hsv[0], sat, v) to hsvToArgb(hsv[0], (sat * 1.1f).coerceAtMost(0.7f), v * 0.5f)
}

private fun hsvToArgb(h: Float, s: Float, v: Float): Int {
    val c = v * s; val x = c * (1 - kotlin.math.abs((h / 60f) % 2f - 1)); val m = v - c
    val (r, g, b) = when ((h / 60f).toInt().coerceIn(0, 5)) {
        0 -> Triple(c, x, 0f); 1 -> Triple(x, c, 0f); 2 -> Triple(0f, c, x)
        3 -> Triple(0f, x, c); 4 -> Triple(x, 0f, c); else -> Triple(c, 0f, x)
    }
    fun ch(f: Float) = ((f + m) * 255f).toInt().coerceIn(0, 255)
    return (0xFF shl 24) or (ch(r) shl 16) or (ch(g) shl 8) or ch(b)
}

/**
 * Batch 523: the app icon's side (dp) on a card [w] x [h] dp: a square tile 46 % of its short side, a wide capsule / hero
 * 52 % of its height; never under 28 dp (readable) nor over 160 dp (an icon is not artwork - no blow-up). Pure.
 */
internal fun appArtIconSide(w: Float, h: Float, wide: Boolean): Float =
    (if (wide) h * 0.52f else minOf(w, h) * 0.46f).coerceIn(28f, 160f).coerceAtMost(minOf(w, h) * 0.9f)

/**
 * Update 319 / 371: [src] baked in [tint] for [look]: the app's own monochrome icon filled with it, its shape alone (Solid),
 * or its symbol with the light parts solid and the dark ones fainter (Detail). L1 [shortcut] tiles keep the light and dark
 * of the symbol in shades of the accent (the look chosen there). One colour operation only: the Image gets no filter.
 */
private fun tintedIcon(src: ImageBitmap, look: com.shelf.launcher.data.IconQuality.Look, tint: Color, shortcut: Boolean): ImageBitmap {
    val s = src.asAndroidBitmap()
    val out = android.graphics.Bitmap.createBitmap(s.width, s.height, android.graphics.Bitmap.Config.ARGB_8888)
    val argb = android.graphics.Color.argb((tint.alpha * 255).toInt(), (tint.red * 255).toInt(), (tint.green * 255).toInt(), (tint.blue * 255).toInt())
    val p = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
    val flat = look == com.shelf.launcher.data.IconQuality.Look.MONO || look == com.shelf.launcher.data.IconQuality.Look.SOLID
    p.colorFilter = if (flat) android.graphics.PorterDuffColorFilter(argb, android.graphics.PorterDuff.Mode.SRC_IN)
    else if (shortcut) {
        // Brightened a little so dark icons don't vanish on the dark tile.
        val r = 0.35f + 0.9f * tint.red; val g = 0.35f + 0.9f * tint.green; val b = 0.35f + 0.9f * tint.blue
        android.graphics.ColorMatrixColorFilter(floatArrayOf(
            0.299f * r, 0.587f * r, 0.114f * r, 0f, 0f,
            0.299f * g, 0.587f * g, 0.114f * g, 0f, 0f,
            0.299f * b, 0.587f * b, 0.114f * b, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        ))
    } else android.graphics.ColorMatrixColorFilter(floatArrayOf(
        0f, 0f, 0f, 0f, tint.red * 255f,
        0f, 0f, 0f, 0f, tint.green * 255f,
        0f, 0f, 0f, 0f, tint.blue * 255f,
        0.65f * 0.299f, 0.65f * 0.587f, 0.65f * 0.114f, 0.35f, 0f
    ))
    android.graphics.Canvas(out).drawBitmap(s, 0f, 0f, p)
    return out.asImageBitmap()
}

/**
 * Update 173: [cover], or for an app without art of its own its icon (as the bitmap the drawn cartridges, discs and cases
 * print on their label / in their window) — they stayed blank in the grid, Hero carousel, tile home and case stacks.
 */
@Composable
internal fun coverOrAppIcon(g: com.shelf.launcher.data.Game, cover0: Any?): Any? {
    val cover = if (cover0 is String) liveArt(cover0) else cover0 // (884, D868: a cover that failed is none)
    val want = cover == null && g.sourceType == com.shelf.launcher.data.SourceType.APP
    val icon = if (want) rememberOwnAppIcon(g.packageName) else null
    val bmp = icon?.let { androidx.compose.runtime.remember(it) { it.asAndroidBitmap() } }
    return cover ?: bmp
}

/**
 * Batch 523: each app's ground tones, measured once from its icon (a hardware bitmap copied once) and kept for the run —
 * a home screen of app tiles redrew and re-measured them per card before.
 */
internal object AppArtTones {
    private val cache = android.util.LruCache<String, Pair<Int, Int>>(256)
    fun of(packageName: String?, icon: androidx.compose.ui.graphics.ImageBitmap): Pair<Int, Int> {
        val key = packageName ?: "#" + System.identityHashCode(icon)
        cache.get(key)?.let { return it }
        val t = appArtTones(runCatching {
            averageColor(icon.asAndroidBitmap().let { b -> if (b.isHardwareBitmap()) b.copy(android.graphics.Bitmap.Config.ARGB_8888, false) else b })
        }.getOrDefault(0xFF2A2F3A.toInt()))
        cache.put(key, t)
        return t
    }
}


/**
 * 777 (owner 29 Nov, Smart Artwork Fallback tier C: "Android games and apps without proper wide artwork still look unattractive
 * beside games with official capsules"): an app's wide card built from its own icon -
 *  - the ground: the icon's own colours as a soft field (the icon read down to a 4 x 3 grid, each cell kept in a calm, readable
 *    range - AppAmbient - and scaled up smoothly: one tiny picture per app, made once and kept);
 *  - the reading side (left) shaded so a name printed there - the layout's own, or [title] - reads on any icon;
 *  - the icon itself whole, at its own proportions, on the right, never blown up (at most ~58 % of the card's height, loaded at
 *    the size it is drawn - rememberSharpAppIcon), on a soft light in its colour with a contact shadow under it.
 * Its own wide art (picked in Artwork & details) or TV banner wins over all of it (tier A). No icon: [MissingArtPlate].
 */
@Composable
internal fun StyledAppCapsule(packageName: String?, modifier: Modifier, title: String? = null) {
    val banner = rememberAppBanner(packageName)
    if (banner != null) Box(modifier.clipToBounds()) {
        Image(banner, null, contentScale = ContentScale.Crop, filterQuality = androidx.compose.ui.graphics.FilterQuality.High, modifier = Modifier.fillMaxSize())
    } else AppArtScene(packageName, modifier, title)
}

/**
 * 812 (owner 2 Dec: "genuinely attractive icon-based artwork, not just colored rectangles with names ... adapt the composition to
 * wide capsules, portrait tiles, square cards, banners and full-screen heroes"): an app's / emulator's / utility's artwork built
 * from its own icon, composed for the slot's shape ([appSceneOf] / [appScenePlace], pure):
 *  - the ground: the icon's own colours as a soft field (AppAmbient, one tiny picture per app, made once), a soft light from the
 *    top left, a glow in the icon's colour round the icon and two faint rings - the icon's "stage";
 *  - the icon whole and sharp at its own proportions (loaded at the size drawn, never above 1.5 x a bitmap icon's own pixels),
 *    with a contact shadow;
 *  - [title] (only where the layout doesn't print the name): bold, white, shadowed, whole (wraps, steps down, never cut):
 *    beside the icon on a banner, under it (centred) on a square / portrait tile, on the shaded left of a wide card / hero.
 * Wide card / hero: the icon right ([iconX]); banner: left of the name; square / portrait: centred, upper part. [reserveBottom]:
 * the slot's bottom share kept clear (a card's own name / buttons along its foot). No icon: [MissingArtPlate] in its hue.
 * Nothing per frame: the field and tones are cached, the request remembered.
 */
@Composable
internal fun AppArtScene(packageName: String?, modifier: Modifier, title: String? = null, iconX: Float = STYLED_ICON_X, reserveBottom: Float = 0f,
    /** 812: the slot's top share kept clear (the screen saver's clock). */ reserveTop: Float = 0f) {
    val small = rememberOwnAppIcon(packageName)
    if (small == null) {
        MissingArtPlate(null, packageName?.hashCode()?.let { ((it % 360) + 360) % 360 } ?: 210, modifier = modifier, title = title)
        return
    }
    val amb = AppAmbient.of(packageName, small)
    val density = androidx.compose.ui.platform.LocalDensity.current
    BoxWithConstraints(modifier.clipToBounds()) {
        val w = maxWidth.value; val h = maxHeight.value
        val scene = appSceneOf(w, h)
        val p = appScenePlace(scene, w, h, title != null, iconX, reserveBottom, reserveTop)
        // (779: never drawn larger than 1.5 x a bitmap icon's own pixels - a small legacy icon stays a crisp mark.)
        val nativeCap = packageName?.let { AppIconCache.nativeIconPx(it) }?.let { px -> with(density) { (px * 1.5f).toDp().value } }
        val side = (if (nativeCap != null) minOf(p[2], nativeCap) else p[2]).dp
        val cx = p[0].dp; val cy = p[1].dp
        val glow = Color(amb.glow)
        Image(amb.field, null, contentScale = ContentScale.FillBounds, filterQuality = androidx.compose.ui.graphics.FilterQuality.High, modifier = Modifier.fillMaxSize())
        val stage = scene != AppScene.TINY && scene != AppScene.BANNER
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            // a soft light from the top left: the field reads as lit space, not a flat band
            drawRect(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.07f), Color.Transparent), androidx.compose.ui.geometry.Offset.Zero,
                androidx.compose.ui.geometry.Offset(size.width * 0.6f, size.height)))
            // the reading side: a wide card / hero darker on the left, a titled tile darker along its foot
            when {
                scene == AppScene.WIDE || scene == AppScene.HERO -> drawRect(Brush.horizontalGradient(
                    0f to Color.Black.copy(alpha = 0.58f), 0.5f to Color.Black.copy(alpha = 0.22f), 1f to Color.Black.copy(alpha = 0.08f)))
                title != null && (scene == AppScene.SQUARE || scene == AppScene.PORTRAIT) -> drawRect(Brush.verticalGradient(
                    0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.5f)))
                title != null && scene == AppScene.BANNER -> drawRect(Color.Black.copy(alpha = 0.16f))
                else -> Unit
            }
            val c = androidx.compose.ui.geometry.Offset(cx.toPx(), cy.toPx())
            val r = side.toPx()
            drawCircle(Brush.radialGradient(listOf(glow.copy(alpha = 0.42f), Color.Transparent), c, r * 1.2f), r * 1.2f, c)
            if (stage) {
                drawCircle(Color.White.copy(alpha = 0.07f), r * 0.98f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(maxOf(1f, r * 0.022f)))
                drawCircle(Color.White.copy(alpha = 0.04f), r * 1.5f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(maxOf(1f, r * 0.016f)))
            }
            // contact shadow: a soft ellipse just under the icon
            val sh = androidx.compose.ui.geometry.Size(r * 0.95f, r * 0.2f)
            val at = androidx.compose.ui.geometry.Offset(c.x - sh.width / 2f, c.y + r * 0.44f)
            drawOval(Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent),
                androidx.compose.ui.geometry.Offset(c.x, at.y + sh.height / 2f), sh.width / 2f), at, sh)
        }
        val sharp = rememberSharpAppIcon(packageName, small, with(density) { side.toPx() })
        Image(
            sharp ?: small, null, contentScale = ContentScale.Fit, filterQuality = androidx.compose.ui.graphics.FilterQuality.High,
            modifier = Modifier.offset(x = cx - side / 2, y = cy - side / 2).size(side).clip(RoundedCornerShape(side * 0.22f))
        )
        if (title != null && p[5] > 0f && p[6] > 0f) {
            val center = p[7] == 1f
            val fs = with(density) { appSceneTitleDp(scene, w, h).dp.toSp() }
            Box(Modifier.offset(p[3].dp, p[4].dp).size(p[5].dp, p[6].dp),
                contentAlignment = when { center -> Alignment.TopCenter; scene == AppScene.BANNER -> Alignment.CenterStart; else -> Alignment.BottomStart }) {
                FullText(title, Color.White, fs, maxLines = if (scene == AppScene.PORTRAIT) 3 else 2, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    lineHeight = androidx.compose.ui.unit.TextUnit(1.15f, androidx.compose.ui.unit.TextUnitType.Em), reserve = false, wholeWords = true,
                    textAlign = if (center) androidx.compose.ui.text.style.TextAlign.Center else null,
                    style = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.6f),
                        androidx.compose.ui.geometry.Offset(0f, 2f), 6f)))
            }
        }
    }
}

/** 812: the shapes an app scene is composed for. */
internal enum class AppScene { TINY, BANNER, WIDE, HERO, SQUARE, PORTRAIT }

/** 812: the scene for a [w] x [h] dp slot: under 56 dp a lone icon; a short strip (under 88 dp high) or 3:1 and wider a banner;
 *  wider than 1.3:1 a wide card (a hero from 300 dp high); 0.8-1.3 square; narrower portrait. Pure. */
internal fun appSceneOf(w: Float, h: Float): AppScene {
    if (w <= 0f || h <= 0f) return AppScene.TINY
    val a = w / h
    return when {
        minOf(w, h) < 56f -> AppScene.TINY
        a >= 3f || (a >= 1.3f && h < 88f) -> AppScene.BANNER
        a >= 1.3f && h >= 300f -> AppScene.HERO
        a >= 1.3f -> AppScene.WIDE
        a >= 0.8f -> AppScene.SQUARE
        else -> AppScene.PORTRAIT
    }
}

/**
 * 812: where an app scene puts its icon and its name, dp: [cx, cy, side, textX, textY, textW, textH, centred (1 / 0)] (text size 0
 * = no name). The icon is a mark, never artwork: at most 176 dp, at least 24 dp (or the slot), whole inside the slot. Pure.
 */
internal fun appScenePlace(scene: AppScene, w: Float, h: Float, titled: Boolean, iconX: Float = STYLED_ICON_X, reserveBottom: Float = 0f,
                           reserveTop: Float = 0f): FloatArray {
    val top = h * reserveTop.coerceIn(0f, 0.4f)
    val room = (h * (1f - reserveBottom.coerceIn(0f, 0.6f)) - top).coerceAtLeast(h * 0.2f)
    val m = minOf(w, room)
    return appScenePlaceIn(scene, w, room, m, titled, iconX).also { it[1] += top; it[4] += top }
}

private fun appScenePlaceIn(scene: AppScene, w: Float, room: Float, m: Float, titled: Boolean, iconX: Float): FloatArray {
    fun cap(s: Float) = s.coerceAtMost(176f).coerceAtLeast(minOf(24f, m * 0.9f)).coerceAtMost(m * 0.9f)
    return when (scene) {
        AppScene.TINY -> { val s = cap(m * 0.66f); floatArrayOf(w / 2f, room / 2f, s, 0f, 0f, 0f, 0f, 0f) }
        AppScene.BANNER -> {
            val s = cap(minOf(room * 0.64f, w * 0.3f))
            if (titled) {
                val pad = maxOf(8f, room * 0.18f)
                val tx = pad + s + pad
                floatArrayOf(pad + s / 2f, room / 2f, s, tx, 0f, (w - tx - pad).coerceAtLeast(0f), room, 0f)
            } else floatArrayOf(w * iconX, room / 2f, s, 0f, 0f, 0f, 0f, 0f)
        }
        AppScene.WIDE, AppScene.HERO -> {
            val s = cap(if (scene == AppScene.HERO) minOf(room * 0.46f, w * 0.26f, 176f) else styledIconSide(w, room))
            val cx = w * iconX
            val tw = (cx - s / 2f - w * 0.08f - w * 0.05f).coerceAtLeast(0f)
            floatArrayOf(cx, room / 2f, s, w * 0.05f, 0f, if (titled) tw else 0f, if (titled) room * 0.9f else 0f, 0f)
        }
        AppScene.SQUARE, AppScene.PORTRAIT -> {
            val portrait = scene == AppScene.PORTRAIT
            val k = if (titled) (if (portrait) 0.36f else 0.38f) else (if (portrait) 0.45f else 0.5f)
            // sized by the width on a portrait tile, but never taller than the room above its centre allows (a short band left
            // between reserved top / bottom bands)
            val s = cap(minOf(if (titled) (if (portrait) w * 0.54f else m * 0.42f) else (if (portrait) w * 0.56f else m * 0.5f), room * k * 2f))
            val cy = room * k
            val ty = cy + s / 2f + room * 0.07f
            floatArrayOf(w / 2f, cy, s, w * 0.07f, ty, if (titled) w * 0.86f else 0f, if (titled) (room - ty - room * 0.04f).coerceAtLeast(0f) else 0f, 1f)
        }
    }
}

/** 812: the name's size (dp) on an app scene: by the slot's height on wide / banner / hero slots, by its width on tiles; 11-30. Pure. */
internal fun appSceneTitleDp(scene: AppScene, w: Float, h: Float): Float = when (scene) {
    AppScene.WIDE, AppScene.HERO -> (h * 0.13f).coerceIn(14f, 30f)
    AppScene.BANNER -> (h * 0.26f).coerceIn(12f, 22f)
    else -> (minOf(w, h) * 0.11f).coerceIn(11f, 22f)
}

/** 777: where the styled capsule's icon stands across the card (its centre, share of the width). */
internal const val STYLED_ICON_X = 0.74f

/** 777: the styled capsule's icon side (dp) on a [w] x [h] dp card: ~58 % of its height, at most 30 % of its width and 176 dp,
 *  never under 32 dp - the icon is a mark, not artwork; never blown up. Pure. */
internal fun styledIconSide(w: Float, h: Float): Float = minOf(h * 0.58f, w * 0.30f, 176f).coerceAtLeast(minOf(32f, h * 0.9f))

/** 842 (pure, D712): the lines a plate's name may take: three (two on a low card) as before; a very long name as many as fit ([room]), six at most. */
internal fun styledTitleLines(length: Int, tall: Boolean, room: Int): Int = when {
    !tall -> 2
    length > STYLED_TITLE_LONG -> room.coerceIn(3, 6)
    else -> 3
}
private const val STYLED_TITLE_LONG = 44

/** 777: a name on a styled / plain card's calm side - bold, white, shadowed, whole (FullText: wraps, steps down, never "…"). */
@Composable
internal fun StyledTitle(title: String, modifier: Modifier, cardH: androidx.compose.ui.unit.Dp) {
    val size = with(androidx.compose.ui.platform.LocalDensity.current) { (cardH * 0.13f).coerceIn(14.dp, 30.dp).toSp() }
    // (835, D608: "The Legend O" slid on Cinema's tile with room above it - a third line where the card is tall enough.)
    // (842, D712 - Flip 2, Cinema: a name of 80 letters slid on one line. One longer than three lines hold takes the lines the card has room for.)
    val room = with(androidx.compose.ui.platform.LocalDensity.current) { (cardH * 0.8f / (fitMin(size).toDp() * 1.15f)).toInt() }
    FullText(title, Color.White, size, modifier, maxLines = styledTitleLines(title.length, cardH >= 70.dp, room), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        lineHeight = androidx.compose.ui.unit.TextUnit(1.15f, androidx.compose.ui.unit.TextUnitType.Em), reserve = false, wholeWords = true,
        style = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.6f),
            androidx.compose.ui.geometry.Offset(0f, 2f), 6f)))
}

/**
 * 777 / 779 (tier D: "completely missing artwork", Automatic - owner after 778: "too dark and visually generic"): a plate in the
 * console's own colour (its badge colour, consoleColor; the game's hue where there is no console) kept in a bright but readable
 * range ([plateTones]: white text stays >= 4.5:1), a faint diagonal weave, the console's logo clear on the right; the layout's name
 * over it as before, or [title]. One draw, nothing loaded. [platform] null (an app with no icon): its hue, no logo.
 */
@Composable
internal fun MissingArtPlate(platform: String?, hue: Int, modifier: Modifier, title: String? = null,
    /** The console's logo (off where the layout centres the name over the plate). */
    logo: Boolean = true,
    /** 829: the plate's lower part (0..1) covered by the layout's own text or cards: the console sits above it. */
    reserveBottom: Float = 0f,
    /** 832: how wide the console may be (of the plate) - less where the layout's text reaches past the middle. */
    logoWidth: Float = 0.4f) {
    val base = if (platform != null && !com.shelf.launcher.data.isCollectionKey(platform)) consoleColor(platform).toArgb() else Color.hsl(hue.toFloat(), 0.5f, 0.4f).toArgb()
    val (top, bottom) = androidx.compose.runtime.remember(base) { plateTones(base) }
    // (844: a plain Box - a card that grows made its plate again on every frame.)
    Box(modifier.clipToBounds().background(Brush.linearGradient(listOf(Color(top), Color(bottom))))) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val step = 14.dp.toPx(); val w = 1.dp.toPx()
            var x = -size.height
            while (x < size.width) {
                drawLine(Color.White.copy(alpha = 0.06f), androidx.compose.ui.geometry.Offset(x, size.height), androidx.compose.ui.geometry.Offset(x + size.height, 0f), w)
                x += step
            }
            // a soft light from the upper right, where the logo sits
            drawRect(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.12f), Color.Transparent),
                androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.3f), size.maxDimension * 0.6f))
        }
        // the reading side (left) a little darker for the layout's name
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to Color.Black.copy(alpha = 0.22f), 0.55f to Color.Transparent)))
        if (logo && platform != null && !com.shelf.launcher.data.isCollectionKey(platform)) Box(
            // (829: the console itself - Voltcap's picture of it, else its logo - whole and clear, not a faint mark)
            Modifier.fillMaxWidth().fillMaxHeight(1f - reserveBottom), contentAlignment = Alignment.CenterEnd
        ) { ConsolePicture(platform, Modifier.layout { m, c ->
            val gap = (c.maxWidth * 0.05f).roundToInt() // (clear of the right edge)
            val p = m.measure(androidx.compose.ui.unit.Constraints.fixed(((c.maxWidth - gap) * logoWidth).roundToInt(), (c.maxHeight * 0.72f).roundToInt()))
            layout(p.width + gap, p.height) { p.place(0, 0) }
        }) }
        if (title != null) BoxWithConstraints(Modifier.fillMaxSize()) { StyledTitle(title, Modifier.align(Alignment.BottomStart).padding(start = maxWidth * 0.05f, bottom = maxHeight * 0.1f)
            .fillMaxWidth(0.56f), maxHeight) }
    }
}

/**
 * 779: the plate's two tones from a console colour [argb]: its hue, saturation 0.35-0.7, the top at lightness 0.38 and the bottom
 * at 0.2 - brighter than 777's (0.27 / 0.12) and still dark enough that white text on it keeps >= 4.5:1 contrast. Pure.
 */
internal fun plateTones(argb: Int): Pair<Int, Int> {
    val r = ((argb shr 16) and 255) / 255f; val g = ((argb shr 8) and 255) / 255f; val b = (argb and 255) / 255f
    val mx = maxOf(r, g, b); val mn = minOf(r, g, b); val d = mx - mn
    val l = (mx + mn) / 2f
    val sRaw = if (d == 0f) 0f else d / (1f - kotlin.math.abs(2f * l - 1f))
    val h = when {
        d == 0f -> 0f
        mx == r -> 60f * (((g - b) / d) % 6f)
        mx == g -> 60f * (((b - r) / d) + 2f)
        else -> 60f * (((r - g) / d) + 4f)
    }.let { if (it < 0f) it + 360f else it }
    val s = if (sRaw < 0.08f) sRaw else sRaw.coerceIn(0.35f, 0.7f)
    // (yellow / green hues are bright at any lightness: step down until white text keeps 4.5:1)
    var top = 0.38f
    while (top > 0.2f && whiteContrastOn(Color.hsl(h, s, top).toArgb()) < PLATE_MIN_CONTRAST) top -= 0.02f
    return Color.hsl(h, s, top).toArgb() to Color.hsl((h + 12f) % 360f, s, minOf(0.2f, top * 0.55f)).toArgb()
}

/** 779: white text on the plate keeps at least this contrast (WCAG AA for normal text). */
internal const val PLATE_MIN_CONTRAST = 4.5f

/** 779: the WCAG relative luminance of [argb] (for the contrast checks). Pure. */
internal fun relLuminance(argb: Int): Float {
    fun ch(v: Int): Float { val c = v / 255f; return if (c <= 0.03928f) c / 12.92f else Math.pow(((c + 0.055f) / 1.055f).toDouble(), 2.4).toFloat() }
    return 0.2126f * ch((argb shr 16) and 255) + 0.7152f * ch((argb shr 8) and 255) + 0.0722f * ch(argb and 255)
}

/** 779: contrast ratio of white text on [argb]. Pure. */
internal fun whiteContrastOn(argb: Int): Float = 1.05f / (relLuminance(argb) + 0.05f)

/**
 * 777: each app's ambient field (its icon read down to a 4 x 3 grid of calm colours) and its glow colour - made once per app from
 * the icon already loaded, kept for the run (a few bytes each). Browsing never makes one twice.
 */
internal object AppAmbient {
    class Look(val field: ImageBitmap, val glow: Int)
    private val cache = LruCache<String, Look>(128)
    fun of(packageName: String?, icon: ImageBitmap): Look {
        val key = packageName ?: "#" + System.identityHashCode(icon)
        cache.get(key)?.let { return it }
        val look = runCatching { make(icon.asAndroidBitmap().let { b -> if (b.isHardwareBitmap()) b.copy(android.graphics.Bitmap.Config.ARGB_8888, false) else b }) }
            .getOrElse { Look(android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888).apply { eraseColor(0xFF2A2F3A.toInt()) }.asImageBitmap(), 0xFF5A6070.toInt()) }
        cache.put(key, look)
        return look
    }
    private fun make(src: android.graphics.Bitmap): Look {
        val s = android.graphics.Bitmap.createScaledBitmap(src, 48, 48, true)
        val px = IntArray(48 * 48); s.getPixels(px, 0, 48, 0, 0, 48, 48)
        val cells = ambientCells(px, 48, 48, AMB_COLS, AMB_ROWS)
        val field = android.graphics.Bitmap.createBitmap(cells.map { ambientCell(it) }.toIntArray(), AMB_COLS, AMB_ROWS, android.graphics.Bitmap.Config.ARGB_8888)
        return Look(field.asImageBitmap(), ambientGlow(ambientCells(px, 48, 48, 1, 1)[0]))
    }
}

/** 777: the ambient field's grid (3 x 2 cells, scaled up smoothly: soft gradients, no blotches). */
internal const val AMB_COLS = 3
internal const val AMB_ROWS = 2

/**
 * 777: an icon's colour per cell of a [cols] x [rows] grid, from its COLOURED pixels only - transparent corners and the white /
 * black / grey of its glyph left out (they made a grey smudge in the field); a cell with none takes the icon's colour overall;
 * an icon with no colour at all (a grey glyph) its plain average. [px] [w] x [h] ARGB. Pure (no Android).
 */
internal fun ambientCells(px: IntArray, w: Int, h: Int, cols: Int, rows: Int): IntArray {
    fun coloured(c: Int): Boolean {
        if ((c ushr 24) < 128) return false
        val r = (c shr 16) and 255; val g = (c shr 8) and 255; val b = c and 255
        val mx = maxOf(r, g, b); val mn = minOf(r, g, b)
        return mx > 40 && (mx - mn) * 100 >= mx * 18 // saturation >= 0.18, not near-black
    }
    fun avg(pred: (Int, Int, Int) -> Boolean): Int? {
        var r = 0L; var g = 0L; var b = 0L; var n = 0
        for (y in 0 until h) for (x in 0 until w) { val c = px[y * w + x]; if (pred(x, y, c)) { r += (c shr 16) and 255; g += (c shr 8) and 255; b += c and 255; n++ } }
        return if (n == 0) null else (0xFF shl 24) or ((r / n).toInt() shl 16) or ((g / n).toInt() shl 8) or (b / n).toInt()
    }
    val all = avg { _, _, c -> coloured(c) } ?: avg { _, _, c -> (c ushr 24) >= 128 } ?: 0xFF2A2F3A.toInt()
    return IntArray(cols * rows) { i ->
        val cx = i % cols; val cy = i / cols
        avg { x, y, c -> x * cols / w == cx && y * rows / h == cy && coloured(c) } ?: all
    }
}

/** 777: one ambient cell - the icon's colour kept calm and readable under white text: saturation 0.18-0.6, brightness 0.2-0.4. Pure. */
internal fun ambientCell(argb: Int): Int {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(argb, hsv)
    hsv[1] = if (hsv[1] < 0.06f) hsv[1] else hsv[1].coerceIn(0.18f, 0.6f)
    hsv[2] = hsv[2].coerceIn(0.2f, 0.4f)
    return android.graphics.Color.HSVToColor(255, hsv)
}

/** 777: the light behind the icon - its average colour, brighter and a little richer. Pure. */
internal fun ambientGlow(argb: Int): Int {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(argb, hsv)
    hsv[1] = if (hsv[1] < 0.06f) hsv[1] else hsv[1].coerceIn(0.3f, 0.7f)
    hsv[2] = 0.85f
    return android.graphics.Color.HSVToColor(255, hsv)
}
