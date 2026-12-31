package com.shelf.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.shelf.launcher.data.ConsoleArt
import com.shelf.launcher.data.Game

/*
 * Update 829 (owner: "don't leave anything without any logo or picture"): a game with no picture of its own.
 * 53 layouts drew it as a plate with only its name, and about thirty small places (lists, thumbs, bubbles, records, the pocket
 * screens ...) as a plain dark square. All of them show the console now: Voltcap's own picture of it (ConsoleArt - your pick),
 * else its logo, on the console's colour (MissingArtPlate), with the name where the place has the room. Missing wide artwork ›
 * As designed / Crop to fill keep what each layout drew before.
 */

/** What a no-picture tile shows, and the part of it ([share], 0..1) the name takes. */
internal enum class NoArtPlan { PICTURE, STACK, SIDE, NAME }

/**
 * The plan for a tile of [w] x [h] dp. [named]: it carries a name; [fits]: whether the whole name reads in that much room (dp).
 * The picture takes what is left beside the name (a wide tile) or under it, and never makes the name smaller than it may be or cut:
 * where both don't fit the name stays alone ([optional]: the picture does - the name is written beside the tile). Pure.
 */
internal fun noArtPlan(w: Float, h: Float, named: Boolean, optional: Boolean = false, fits: (Float, Float) -> Boolean): Pair<NoArtPlan, Float> {
    if (!named) return NoArtPlan.PICTURE to 0f
    if (w > h * 1.25f) for (s in NO_ART_SIDE) if (w * (1f - s) >= NO_ART_MIN && fits(w * s, h)) return NoArtPlan.SIDE to s
    for (s in NO_ART_STACK) if (h * (1f - s) >= NO_ART_MIN && fits(w, h * s)) return NoArtPlan.STACK to s
    return (if (optional) NoArtPlan.PICTURE else NoArtPlan.NAME) to 1f
}
/** 909: the plans made, kept: up to sixteen text measurements each, again for every tile that came back into view. */
private val plans = android.util.LruCache<List<Any?>, Pair<Dp, Pair<NoArtPlan, Float>>>(600)
private val NO_ART_SIDE = floatArrayOf(0.5f, 0.56f, 0.62f)
private val NO_ART_STACK = floatArrayOf(0.44f, 0.5f, 0.56f, 0.62f, 0.68f)
/** The console is still a picture at this height / width (dp). */
internal const val NO_ART_MIN = 20f

/** The width (px) a console's picture is decoded at for one drawn [px] wide: one of a few shared sizes, never smaller. Pure. */
private fun consolePictureRequest(context: android.content.Context, model: String, bucket: Int) =
    coil.request.ImageRequest.Builder(context).data(model).size(bucket, bucket * 2 / 3).precision(coil.size.Precision.INEXACT)
        .memoryCacheKey("$model|pic|$bucket")
        // (890, D876: the same picture in another size, if there is one, stands there while this one is read.)
        .apply { val cache = coil.Coil.imageLoader(context).memoryCache
            (CONSOLE_BUCKETS.filter { it > bucket } + CONSOLE_BUCKETS.filter { it < bucket }.reversed()).firstOrNull { cache?.get(coil.memory.MemoryCache.Key("$model|pic|$it")) != null }
                ?.let { placeholderMemoryCacheKey("$model|pic|$it") } }
        .build()

/** 888 (D876): the sizes the console pictures on screen were asked at last; the next categories' consoles are made ready at the same ones. */
private object ConsoleSizes {
    private val last = ArrayDeque<Int>()
    fun used(bucket: Int) = synchronized(last) { last.remove(bucket); last.addFirst(bucket); if (last.size > 3) last.removeLast(); Unit }
    fun now(): List<Int> = (synchronized(last) { last.toList() } + listOf(180, 270)).distinct() // (890: a tile's sizes always - after one large picture only its size was made)
}

/** 888 (D876): [platform]'s picture ready before a drawn cover asks for it (its tile stood without the console for two frames). */
internal fun warmConsolePicture(context: android.content.Context, platform: String) {
    val model = ConsoleArt.model(platform) ?: return
    val loader = coil.Coil.imageLoader(context)
    ConsoleSizes.now().forEach { b -> consolePictureRequest(context, model, b).let { r -> if (r.memoryCacheKey?.let { loader.memoryCache?.get(it) } == null) loader.enqueue(r) } }
}

internal fun consolePictureBucket(px: Int): Int = CONSOLE_BUCKETS.firstOrNull { it >= px } ?: CONSOLE_BUCKETS.last()
private val CONSOLE_BUCKETS = intArrayOf(120, 180, 270, 400, 600, 900, 1200)

/** The soft light a console stands on: an ellipse of light behind it, wider than its box (835: drawn by itself where the picture's own layer would cut it off). */
@Composable
internal fun ConsoleLight(modifier: Modifier = Modifier.fillMaxSize()) = Canvas(modifier) {
    val pw = minOf(size.width, size.height * 1.5f) * 0.62f; val ph = pw * 0.62f
    drawContext.canvas.save()
    drawContext.canvas.translate(center.x, center.y); drawContext.canvas.scale(1f, ph / pw)
    drawCircle(Brush.radialGradient(0f to Color.White.copy(alpha = 0.42f), 0.55f to Color.White.copy(alpha = 0.18f), 1f to Color.Transparent,
        center = Offset.Zero, radius = pw), pw, Offset.Zero)
    drawContext.canvas.restore()
}

/** [platform]'s console: Voltcap's picture of it whole, on a soft light (a black console on a dark plate stays visible), else its white logo. */
@Composable
internal fun ConsolePicture(platform: String, modifier: Modifier, light: Boolean = true) {
    val context = LocalContext.current
    BoxWithConstraints(modifier.clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        val model = ConsoleArt.model(platform)
        var failed by remember(model) { mutableStateOf(false) }
        if (model == null || failed) {
            // (a console with neither: its name, sized to the slot - 'NINTENDO SWITCH 2' was cut to 'NDO SWI' on a 34 dp thumb)
            val slot = if (constraints.hasBoundedWidth) maxWidth else 120.dp
            PlatformLogo(platform, com.shelf.launcher.data.ConsoleNames.let { if (slot < 110.dp) it.short(platform) else it.display(platform) }, Modifier.fillMaxSize(0.88f),
                tint = Color.White, textColor = Color.White, textSize = with(LocalDensity.current) { (slot * 0.2f).coerceIn(6.dp, 26.dp).toSp() })
            return@BoxWithConstraints
        }
        val w = if (constraints.hasBoundedWidth) constraints.maxWidth else 1200
        val h = if (constraints.hasBoundedHeight) constraints.maxHeight else 800
        val drawn = minOf(w.toFloat(), h * 1.5f)
        if (light) ConsoleLight()
        val bucket = consolePictureBucket(drawn.toInt())
        val req = remember(model, bucket, context) {
            consolePictureRequest(context, model, bucket).also { ConsoleSizes.used(bucket) }
        }
        AsyncImage(req, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit, onError = { failed = true })
    }
}

/**
 * The whole no-picture tile: the console's plate, its picture, and [name] (null: the picture alone). [nameSlot] draws the name in the
 * room it was given - by default StyleNamePlate. [badge]: a console badge sits on the tile's corner; the name keeps out of its band.
 * [small]: the caller's tile gives the badge's place to the name (StyleHomes' roomy plate). As designed / Crop: only [nameSlot].
 */
@Composable
internal fun NoArtCover(platform: String?, hue: Int, title: String?, modifier: Modifier = Modifier.fillMaxSize(), lane: BadgeLane? = LocalBadgeLane.current,
    badge: Boolean = lane != null, small: Boolean = false, optional: Boolean = false,
    /** False: the caller drew the plate itself (a slanted frame's room for the name is narrower than the plate). */
    plate: Boolean = true,
    /** 834 (D604): told the share of the width the name stands in, left of the picture (0 = the name isn't beside it) - a chip over the tile keeps off it. */
    nameShare: androidx.compose.runtime.MutableFloatState? = null,
    nameSlot: @Composable () -> Unit = { if (title != null) StyleNamePlate(title, lane = lane, small = small) }) {
    if (!ArtFallback.automatic()) { Box(modifier) { nameSlot() }; return }
    val console = platform?.takeIf { !com.shelf.launcher.data.isCollectionKey(it) }
    // (836, D620: a console without a picture is its logo or its name in letters - the console's name over that stood there twice.)
    val name = title.takeUnless { console != null && ConsoleArt.model(console) == null && saysConsole(it, console) }
    BoxWithConstraints(modifier) {
        if (plate) MissingArtPlate(platform, hue, Modifier.fillMaxSize(), logo = false)
        if (console == null) { nameSlot(); return@BoxWithConstraints }
        val measurer = androidx.compose.ui.text.rememberTextMeasurer()
        val style = androidx.compose.material3.LocalTextStyle.current
        val dens = LocalDensity.current
        val badges = badge && !small && com.shelf.launcher.data.Features.consoleBadges.value
        // (the roomy plate keeps 1 - 2 dp at its edges: on a tile that isn't tiny the name touched the frame)
        val roomForAir = if (small && minOf(maxWidth, maxHeight) >= 64.dp) 3.dp else 0.dp
        val asked = listOf(name, maxWidth, maxHeight, style, dens.density, dens.fontScale, badges, small, optional)
        val (air, planned) = remember(asked) { plans.get(asked) ?: run {
            fun plan(air: Dp) = noArtPlan(maxWidth.value, maxHeight.value, !name.isNullOrBlank(), optional) { w, h ->
                val lost = if (badges) (noArtBand(maxWidth) - noArtBand(w.dp)).coerceAtLeast(0.dp) else 0.dp
                namePlateFitsUnderBand(name.orEmpty(), w.dp - air * 2, h.dp - lost - air, measurer, style, dens, badges = badges, tiny = small)
            }
            // (the console before the margin: where both only fit to the edge, they stay as they were)
            val airy = plan(roomForAir)
            (if (airy.first == NoArtPlan.NAME && roomForAir > 0.dp) 0.dp to plan(0.dp) else roomForAir to airy).also { plans.put(asked, it) }
        } }
        val (plan, share) = planned
        if (nameShare != null) androidx.compose.runtime.SideEffect { nameShare.floatValue = if (plan == NoArtPlan.SIDE) share else 0f }
        val corner = badgeCornerOr(Alignment.TopStart)
        val low = badges && (corner == Alignment.BottomStart || corner == Alignment.BottomEnd || corner == Alignment.BottomCenter)
        // the band the slot does not know of: StyleNamePlate takes it from its own (narrower) room, a plain text not at all
        val slotW = if (plan == NoArtPlan.SIDE) maxWidth * share else maxWidth
        val extra = if (!badges) 0.dp else (noArtBand(maxWidth) - if (lane != null) noArtBand(slotW) else 0.dp).coerceAtLeast(0.dp)
        val slot = Modifier.padding(start = air, end = air, top = if (low) 0.dp else extra + air, bottom = if (low) extra + air else 0.dp)
        when (plan) {
            NoArtPlan.PICTURE -> ConsolePicture(console, Modifier.fillMaxSize().padding(maxWidth * 0.06f, maxHeight * 0.06f))
            NoArtPlan.SIDE -> {
                ConsolePicture(console, Modifier.align(Alignment.CenterEnd).fillMaxWidth(1f - share).fillMaxHeight().padding(end = maxWidth * 0.04f, top = maxHeight * 0.1f, bottom = maxHeight * 0.1f))
                Box(Modifier.align(Alignment.CenterStart).fillMaxWidth(share).fillMaxHeight().then(slot)) { nameSlot() }
            }
            NoArtPlan.STACK -> {
                ConsolePicture(console, Modifier.align(if (low) Alignment.TopCenter else Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(1f - share)
                    .padding(start = maxWidth * 0.07f, end = maxWidth * 0.07f, top = if (low) maxHeight * 0.05f else 0.dp, bottom = if (low) 0.dp else maxHeight * 0.05f))
                Box(Modifier.align(if (low) Alignment.BottomCenter else Alignment.TopCenter).fillMaxWidth().fillMaxHeight(share).then(slot)) { nameSlot() }
            }
            NoArtPlan.NAME -> {
                // (no room for both: the console faint behind the name - a picture only: a word mark there read as a second text under the name)
                if (ConsoleArt.model(console) != null) ConsolePicture(console, Modifier.fillMaxSize().padding(maxWidth * 0.06f, maxHeight * 0.06f).graphicsLayer { alpha = 0.16f }, light = false)
                Box(Modifier.fillMaxSize().padding(top = if (low) 0.dp else extra, bottom = if (low) extra else 0.dp)) { nameSlot() }
            }
        }
    }
}

/** Whether [title] is only [platform]'s name (as a window's plate has it). Pure. */
internal fun saysConsole(title: String?, platform: String): Boolean = title != null && com.shelf.launcher.data.ConsoleNames.let { n ->
    listOf(platform, n.display(platform), n.short(platform)).any { it.equals(title.trim(), ignoreCase = true) } }

/** [NoArtCover] for a game. */
@Composable
internal fun NoArtCover(g: Game, name: String?, modifier: Modifier = Modifier.fillMaxSize(), lane: BadgeLane? = LocalBadgeLane.current, badge: Boolean = lane != null, small: Boolean = false, plate: Boolean = true,
    nameShare: androidx.compose.runtime.MutableFloatState? = null) =
    NoArtCover(g.platform, g.hue, name, modifier, lane, badge, small, plate = plate, nameShare = nameShare)

/** A small picture of a game without one (a list's thumb, a record's label, the picture beside its name): the console alone. As designed: nothing (the caller's ground). */
@Composable
internal fun NoArtThumb(g: Game, modifier: Modifier = Modifier.fillMaxSize()) { if (ArtFallback.automatic()) NoArtCover(g.platform, g.hue, null, modifier, lane = null, badge = false) }

/** The console plate's two tones as a ground (MissingArtPlate's, without its weave) - for a panel that draws its own text over it. */
internal fun consolePlateBrush(g: Game): Brush {
    val base = if (!com.shelf.launcher.data.isCollectionKey(g.platform)) consoleColor(g.platform) else Color.hsl(g.hue.toFloat(), 0.5f, 0.4f)
    val (top, bottom) = plateTones(android.graphics.Color.argb(base.alpha, base.red, base.green, base.blue))
    return Brush.linearGradient(listOf(Color(top), Color(bottom)))
}

/** 847: the ground of a case or spine without a picture: its console's colours once that look is picked (caseConsoleFront), else its hue as before. */
internal fun caseGround(g: Game): Brush = if (com.shelf.launcher.data.Features.caseConsoleFront.state.value && g.appPackage == null && !com.shelf.launcher.data.isCollectionKey(g.platform)) consolePlateBrush(g) else placeholderBrush(g.hue)

/** The console badge's band on a tile [w] wide (StyleNamePlate's sums), 0 under 44 dp. Pure. */
internal fun noArtBand(w: Dp): Dp = if (w < 44.dp) 0.dp else ((w * 0.13f).coerceIn(11.dp, 20.dp) * (BadgeLogos.ART_PILL + 0.6f) - 6.dp).coerceAtLeast(0.dp)

/**
 * The home's background for a game with no picture at all (Automatic): its console's colour, calm and dark, and - on the layouts whose
 * games are a row (the picture's place is free) - the console itself on the right, over the part [reserveBottom] of the screen the row
 * and the names take. Null reserve: the colour alone (the games fill the screen, or the background is blurred).
 */
@Composable
internal fun ArtlessHome(game: Game, reserveBottom: Float?, modifier: Modifier = Modifier.fillMaxSize(),
    /** 832 (D595): the console stands behind the layout's own words (no place is free of them): large and faint, so a name over it reads. */
    behind: Boolean = false) {
    Box(modifier) {
        MissingArtPlate(game.platform, game.hue, Modifier.fillMaxSize(), logo = false)
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.42f)))
        if (reserveBottom != null && !com.shelf.launcher.data.isCollectionKey(game.platform)) Box(Modifier.fillMaxWidth().fillMaxHeight(1f - reserveBottom), contentAlignment = Alignment.CenterEnd) {
            BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
                if (behind) ConsolePicture(game.platform, Modifier.padding(end = maxWidth * 0.06f, top = maxHeight * 0.10f, bottom = maxHeight * 0.10f)
                    .fillMaxWidth(0.5f).fillMaxHeight().graphicsLayer { alpha = 0.32f; compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }, light = false)
                else ConsolePicture(game.platform, Modifier.padding(end = maxWidth * 0.06f, top = maxHeight * 0.14f, bottom = maxHeight * 0.06f).fillMaxWidth(0.42f).fillMaxHeight())
            }
        }
    }
}

/** [ArtlessHome]'s reserve per layout: where its row and names leave the upper / middle right of the screen free. Pure. */
internal fun artlessReserve(layout: com.shelf.launcher.data.HomeLayout): Float? = when (layout) {
    com.shelf.launcher.data.HomeLayout.CLASSIC, com.shelf.launcher.data.HomeLayout.SIDE, com.shelf.launcher.data.HomeLayout.TILES -> 0.38f
    com.shelf.launcher.data.HomeLayout.HUB -> 0.5f
    com.shelf.launcher.data.HomeLayout.BAR, com.shelf.launcher.data.HomeLayout.SPOT -> 0f
    else -> null
}
