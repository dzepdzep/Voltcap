package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/*
 * Update 122: console logos for the folders (Cross menu, the second screen's Games page) — the emblem alone where a
 * console has one (the PlayStation symbol, the N64 cube, the GameCube "G" cube, the Switch icon, the Dreamcast swirl,
 * the Android robot), else its logo without the extra lines of text under it ("PS2", not "PlayStation 2").
 *
 * From Dan Patrick's "v2 Platform Logos (professionally redrawn official versions)" for LaunchBox, credited in
 * Settings (Cross menu › Consoles as folders) and assets/platform_logos/CREDITS.txt. Shipped in assets/platform_logos/<console key>.svg; a console that isn't in
 * the set falls back to the ES-DE logo Voltcap already had (SystemLogos), then to its name.
 */
object PlatformLogos {
    /** Console keys with a logo in assets/platform_logos. */
    private val KEYS = setOf(
        "NES", "SNES", "N64", "GameCube", "Wii", "WiiU", "Switch", "GB", "GBC", "GBA", "NDS", "3DS", "VirtualBoy", "PokemonMini",
        "PS1", "PS2", "PS3", "PS4", "PSP", "PSVita",
        "Genesis", "MasterSystem", "GameGear", "SegaCD", "32X", "Saturn", "Dreamcast",
        "PCEngine", "PCEngineCD", "NeoGeo", "NeoGeoCD", "NeoGeoPocket", "WonderSwan",
        "Atari2600", "Atari7800", "Jaguar", "Lynx", "Xbox", "Xbox360",
        "Vectrex", "Intellivision", "ColecoVision", "PICO8", "Android"
    )

    /**
     * 829 (D579, owner: "don't leave anything without a logo"): consoles and stores that only had their name. On the screens
     * only: a drawn case, box or disc keeps its own print ([forMedia]). No genuine Switch 2 logo at hand: its name stays.
     */
    internal val MORE = setOf("Atari5200", "Famicom", "FDS", "SFC", "SG1000", "CDi", "XboxOne", "XboxSeries", "PS5", "PC", "Epic", "GOG", "Amazon")

    /** Logos drawn in black (made for light backgrounds): shown in white, or they'd vanish on a dark folder. */
    private val MONO = setOf("PS3", "PSP", "PSVita", "NDS", "3DS", "SegaCD", "Vectrex", "Saturn", "Atari2600",
        "SFC", "CDi", "XboxOne", "XboxSeries", "PS5", "Epic", "GOG", "Amazon")

    /** Other names a console goes by in Voltcap, mapped to the key of its logo. */
    // (Batch 521b, badge audit: Mega Drive and TurboGrafx-16 / -CD showed the Genesis / PC Engine logos; they now take their own
    // ES-DE logo (bundled and baked) — the fallback below.)
    private val ALIAS = mapOf(
        "Pico8" to "PICO8"
    )

    private fun key(platform: String): String? = (ALIAS[platform] ?: platform).takeIf { it in KEYS || it in MORE }

    /** The logo's address (an asset Coil loads with its SVG decoder): the redrawn set first, then ES-DE's, else null. */
    fun url(platform: String): String? =
        key(platform)?.let { "file:///android_asset/platform_logos/$it.svg" } ?: com.shelf.launcher.data.SystemLogos.bundled(platform)

    /**
     * 849: colour logos of which half or more is too dark for a dark ground (measured on the baked pictures: under 2.5 : 1 on near-black):
     * the Game Boy family's navy and purple, PS4's blue, Pokemon mini... Where the ground is dark they are shown in white ([whiteOnDark]).
     */
    private val DIM = setOf("GB", "GBC", "GBA", "PS4", "Intellivision", "PICO8", "Atari7800", "PokemonMini", "NeoGeoPocket", "GameGear", "MasterSystem")

    /** 849: [platform]'s logo needs white on a dark ground: drawn in black, or [DIM]. */
    fun whiteOnDark(platform: String): Boolean = key(platform).let { it in MONO || it in DIM }

    /** Whether [platform]'s logo is drawn in black and should be shown in white. */
    fun mono(platform: String): Boolean = key(platform) in MONO

    /** The request [PlatformLogo] makes for [url] (one place, so a prefetch fills the same memory-cache entry). */
    internal fun request(context: android.content.Context, url: String): coil.request.ImageRequest =
        coil.request.ImageRequest.Builder(context).data(url)
            .decoderFactory(coil.decode.SvgDecoder.Factory())
            .size(384).build()

    /**
     * Update 130: decodes these consoles' logos ahead (SVG decoding is slow), so a Cross menu folder sliding into the
     * strip has its logo at once instead of popping in after the other icons. (Update 166: the baked ones are read
     * into [baked] here; only the ES-DE fallbacks still go through Coil.)
     */
    fun prefetch(context: android.content.Context, platforms: List<String>) {
        val loader = coil.Coil.imageLoader(context)
        val app = context.applicationContext
        val list = platforms.distinct()
        // (Read away from the screen's thread; the folders find them already decoded.)
        kotlin.concurrent.thread(name = "logos", isDaemon = true) {
            list.forEach { p -> if (baked(app, p) == null) url(p)?.let { loader.enqueue(request(app, it)) } }
        }
    }

    // ---- Update 166: the logos baked into the app ----

    /** Decoded once and kept for as long as the app runs (a few dozen small pictures, about 6 MB at most). */
    private val bakedCache = java.util.concurrent.ConcurrentHashMap<String, androidx.compose.ui.graphics.ImageBitmap>()
    private val bakedMissing = java.util.Collections.newSetFromMap(java.util.concurrent.ConcurrentHashMap<String, Boolean>())

    /**
     * [platform]'s logo from the app's own pictures (assets/logos_hd, 768 px, made from the SVGs by
     * tools/render3d/rasterlogos.js; 829: twice the size they were, so a big logo isn't soft), read at once and kept: the Cross menu's folders draw it on their first frame and
     * it never pops in again (the SVGs through Coil were slow to decode and were let go with the image cache). Null:
     * no baked logo for it.
     */
    fun baked(context: android.content.Context, platform: String): androidx.compose.ui.graphics.ImageBitmap? {
        key(platform)?.let { return asset(context, "logos_hd/platform_logos/$it.webp") }
        // (A console outside the redrawn set: its ES-DE logo, baked the same way.)
        return com.shelf.launcher.data.SystemLogos.bundled(platform)?.let { bakedForUrl(context, it) }
    }

    /**
     * [baked] for a logo address [url] (a Cross menu tile's): the redrawn set's or ES-DE's SVG in the app's assets →
     * its baked picture (assets/logos_hd); null for anything else.
     */
    fun bakedForUrl(context: android.content.Context, url: String): androidx.compose.ui.graphics.ImageBitmap? {
        val pre = "file:///android_asset/"
        if (!url.startsWith(pre) || !url.endsWith(".svg")) return null
        val path = url.removePrefix(pre).removeSuffix(".svg")
        val dir = path.substringBefore('/', "")
        if (dir != "platform_logos" && dir != "system_logos") return null
        return asset(context, "logos_hd/$dir/${path.substringAfter('/')}.webp")
    }

    /**
     * 829: the logo printed on something drawn (a case's spine and sides, a printed back, an engraving): the 384 px pictures these were
     * made with, and none for the consoles added since ([MORE]) - no drawn case changes its look.
     */
    fun forMedia(context: android.content.Context, platform: String): androidx.compose.ui.graphics.ImageBitmap? {
        val k = key(platform)
        if (k != null) return if (k in MORE) null else asset(context, "platform_logos_png/$k.png")
        val es = com.shelf.launcher.data.SystemLogos.bundled(platform) ?: return null
        return asset(context, "system_logos_png/${es.substringAfterLast('/').removeSuffix(".svg")}.png")
    }

    /** 829: the logo at [url] is drawn in black ([MONO]): on a dark ground it is shown in the ground's light ink. */
    fun blackUrl(url: String?): Boolean = url != null && "/platform_logos/" in url && url.substringAfterLast('/').removeSuffix(".svg") in MONO

    /**
     * Update 286 (Toni: "an icon pack… plain white, so they follow the app's colours"): [platform]'s logo as a plain white
     * icon (assets/platform_icons_mono, made from the baked logos: their shape, with the lettering kept where a logo sits
     * on a plate — Game Boy Advance, Sega CD, Genesis, NES, PC Engine CD — and the N64 cube's faces in shades), drawn
     * tinted in the colour it's given. Null: none for it.
     */
    fun plain(context: android.content.Context, platform: String): androidx.compose.ui.graphics.ImageBitmap? =
        // (829: the added consoles', and Steam's own one-colour logo - its colour one became a plain disc)
        (key(platform) ?: platform.takeIf { it == "Steam" })?.let { asset(context, "platform_icons_mono/$it." + (if (it in KEYS) "png" else "webp")) }

    /** Update 480 (A5): [platform]'s logo for drawing in ONE colour (tinted): the plain icon (lettering kept), else the baked logo. */
    fun oneColour(context: android.content.Context, platform: String): androidx.compose.ui.graphics.ImageBitmap? =
        plain(context, platform) ?: baked(context, platform)?.takeUnless {
            // (Batch 521b: not an ES-DE logo that becomes a solid block in one colour - the caller shows the name.)
            key(platform) == null && com.shelf.launcher.data.SystemLogos.silhouetteUnreadable(platform)
        }

    /** Update 480 (A5): ES-DE's logo for [platform] when it is a different, narrower picture than the redrawn one (GBA's two lines). */
    fun stacked(context: android.content.Context, platform: String): androidx.compose.ui.graphics.ImageBitmap? {
        if (key(platform) == null) return null
        val alt = com.shelf.launcher.data.SystemLogos.bundled(platform)?.let { bakedForUrl(context, it) } ?: return null
        val main = baked(context, platform) ?: return null
        val ra = main.width.toFloat() / main.height; val rb = alt.width.toFloat() / alt.height
        return alt.takeIf { ra > 5f && rb < ra / 2f }
    }

    /** The area (px²) a picture covers when fitted into w × h. */
    fun fitArea(img: androidx.compose.ui.graphics.ImageBitmap, w: Int, h: Int): Float {
        if (img.width <= 0 || img.height <= 0 || w <= 0 || h <= 0) return 0f
        val k = minOf(w.toFloat() / img.width, h.toFloat() / img.height)
        return img.width * k * img.height * k
    }

    private fun asset(context: android.content.Context, path: String): androidx.compose.ui.graphics.ImageBitmap? {
        bakedCache[path]?.let { return it }
        if (path in bakedMissing) return null
        val b = vcTrace("VC:logoDecode") { runCatching { context.assets.open(path).use { android.graphics.BitmapFactory.decodeStream(it) } }.getOrNull() }
        if (b == null) { bakedMissing += path; return null }
        // (829: on a small-memory handheld the half-size copy, as big as these pictures were before)
        val kept = if (path.startsWith("logos_hd/") && com.shelf.launcher.device.MemoryBudget.small(context) && b.width > 1 && b.height > 1)
            android.graphics.Bitmap.createScaledBitmap(b, (b.width / 2).coerceAtLeast(1), (b.height / 2).coerceAtLeast(1), true) else b
        val img = kept.asImageBitmap().also { it.prepareToDraw() }
        bakedCache[path] = img
        return img
    }
}

/**
 * [platform]'s logo, fitted inside [modifier]. [tint] colours the whole logo (a cut-out); otherwise it keeps its own
 * colours (black logos are shown in white, see [blackToWhite]). Without a logo, or when it fails to load, the console's
 * [name] stands in.
 */
@Composable
internal fun PlatformLogo(
    platform: String,
    name: String,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    textColor: Color = Color.White,
    textSize: TextUnit = 13.sp,
    /** Black logos in white (for dark backgrounds); off on a light background (the Cross menu's white folders). */
    blackToWhite: Boolean = true,
    /** Update 286: the plain icon (PlatformLogos.plain) in [textColor] — Other apps a grid of apps, Android its robot. */
    plain: Boolean = false,
    /** 849: with [tint], the two-line wordmark too where it fills the slot far better (the Game Boy Advance's, white on Console stack). */
    stackedTint: Boolean = false
) {
    val context = LocalContext.current
    if (plain) {
        val mono = remember(platform) { PlatformLogos.plain(context, platform) }
        Box(modifier, contentAlignment = Alignment.Center) {
            when {
                mono != null -> SharpImage(mono, name, Modifier.matchParentSize(), colorFilter = ColorFilter.tint(textColor))
                // (676y, D342 - Nova Cross: "OTHER APPS" on its folder was cut to "OT" at x1.0 and x1.3. Any app category draws
                // the apps icon like "App"; another name fits - smaller, then sliding - never cut.)
                platform == "App" || name.contains("app", ignoreCase = true) ->
                    androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.Apps, name, tint = textColor, modifier = Modifier.fillMaxHeight(0.9f).aspectRatio(1f))
                else -> FitText(
                    name.uppercase(), textColor, maxSize = textSize, minSize = textSize * 0.5f, maxLines = 2, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center, slideWhenCut = true
                )
            }
        }
        return
    }
    val url = remember(platform) { PlatformLogos.url(platform) }
    var failed by remember(url) { mutableStateOf(false) }
    // Update 166: the baked logo, there on the first frame (see PlatformLogos.baked).
    val baked = remember(platform) { PlatformLogos.baked(context, platform) }
    // Update 480 (A5, owner: GBA / Sega CD shown as black lines): a colour logo tinted one colour turns into its outline —
    // Game Boy Advance a blob, Sega CD's plate a solid bar. One colour (a tint, or a black logo in white) draws the plain
    // icon instead (PlatformLogos.plain: the same shape with the lettering kept).
    val oneColour = tint ?: (if (blackToWhite && PlatformLogos.mono(platform)) Color.White else null)
    val plainIcon = remember(platform, oneColour != null) { if (oneColour != null) PlatformLogos.plain(context, platform) else null }
    // (… and a very wide wordmark in a squarish slot — GBA's is 8.5 : 1 — gets ES-DE's stacked logo when that fills it far better.)
    val stacked = remember(platform, oneColour != null, stackedTint) {
        if (oneColour == null || stackedTint && !com.shelf.launcher.data.SystemLogos.silhouetteUnreadable(platform)) PlatformLogos.stacked(context, platform) else null
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        // (Batch 521b: an ES-DE logo that turns into a solid block in one colour - Mega Drive, Sega CD, 3DO… - shows the name instead.)
        val oneColourBlock = oneColour != null && plainIcon == null && com.shelf.launcher.data.SystemLogos.silhouetteUnreadable(platform)
        val pic = plainIcon ?: baked?.takeUnless { oneColourBlock }
        if (pic != null) {
            val painter = remember(pic, stacked) { FittedLogoPainter(pic, stacked) }
            androidx.compose.foundation.Image(
                painter, name, contentScale = ContentScale.FillBounds,
                colorFilter = oneColour?.let { ColorFilter.tint(it) },
                modifier = Modifier.matchParentSize()
            )
        } else if (url != null && !failed && !oneColourBlock) {
            val request = remember(url) { PlatformLogos.request(context, url) }
            AsyncImage(
                request, name, contentScale = ContentScale.Fit,
                onError = { failed = true },
                colorFilter = when {
                    tint != null -> ColorFilter.tint(tint)
                    blackToWhite && PlatformLogos.mono(platform) -> ColorFilter.tint(Color.White)
                    else -> null
                },
                modifier = Modifier.matchParentSize()
            )
        } else if (platform == "App" || name.contains("app", ignoreCase = true)) {
            // (676z2, D342 - Nova Cross x1.0 / x1.3: "OTHER APPS" on its folder cut to "OT": app categories draw the apps icon.)
            androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.Apps, name, tint = textColor, modifier = Modifier.fillMaxHeight(0.9f).aspectRatio(1f))
        } else {
            FitText(
                name.uppercase(), textColor, maxSize = textSize, minSize = textSize * 0.5f, maxLines = 2, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, slideWhenCut = true
            )
        }
    }
}

/**
 * Update 480 (A5): draws [main] fitted and centred in whatever room it gets; when [alt] (a stacked version of a very wide
 * wordmark) would cover over 2.2 × the area there, [alt] instead — decided at draw time, so nothing pops in.
 */
private class FittedLogoPainter(
    private val main: androidx.compose.ui.graphics.ImageBitmap,
    private val alt: androidx.compose.ui.graphics.ImageBitmap?
) : androidx.compose.ui.graphics.painter.Painter() {
    private var filter: ColorFilter? = null
    override val intrinsicSize: androidx.compose.ui.geometry.Size get() = androidx.compose.ui.geometry.Size.Unspecified
    override fun applyColorFilter(colorFilter: ColorFilter?): Boolean { filter = colorFilter; return true }
    override fun androidx.compose.ui.graphics.drawscope.DrawScope.onDraw() {
        val w = size.width.toInt(); val h = size.height.toInt()
        if (w <= 0 || h <= 0) return
        val img = if (alt != null && PlatformLogos.fitArea(alt, w, h) > 2.2f * PlatformLogos.fitArea(main, w, h)) alt else main
        val k = minOf(size.width / img.width, size.height / img.height)
        val dw = (img.width * k).toInt().coerceAtLeast(1); val dh = (img.height * k).toInt().coerceAtLeast(1)
        drawImage(
            SharpLevels.pick(img, dw.toFloat(), dh.toFloat()), dstOffset = androidx.compose.ui.unit.IntOffset(((w - dw) / 2), ((h - dh) / 2)),
            dstSize = androidx.compose.ui.unit.IntSize(dw, dh), colorFilter = filter,
            filterQuality = androidx.compose.ui.graphics.FilterQuality.Medium
        )
    }
}
