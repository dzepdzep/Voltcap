package com.shelf.launcher.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import com.shelf.launcher.data.BackgroundStyle
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.ui.theme.ShelfColors
import com.shelf.launcher.ui.theme.ShelfTheme
import com.shelf.launcher.ui.theme.ThemeMotif

/*
 * 844 (owner: "i dont want the 2nd screen to be the same stuff as on the main screen, i want it to be more like a continuation of
 * it and make it more nice to look at"): the lower screen's ground is the main screen's own scene running on - the same room,
 * sky or board, turned over at the seam, so what ends at the main screen's foot goes on at this one's top. It is a STILL (the lite
 * drawing: no clock runs for it) and it steps back towards the foot, where the keys and the words are.
 */

/** What stands behind the home on the main screen now (LauncherScreen tells), for the layouts that draw no room of their own. */
internal object HomeGround {
    class Now(val style: BackgroundStyle, val motif: ThemeMotif?, val colors: ShelfColors?, val wallpaper: String?)
    var now by mutableStateOf(Now(BackgroundStyle.ART, null, null, null))
    fun tell(style: BackgroundStyle, motif: ThemeMotif?, colors: ShelfColors?, wallpaper: String?) {
        val n = now
        if (n.style != style || n.motif != motif || n.colors != colors || n.wallpaper != wallpaper) now = Now(style, motif, colors, wallpaper)
    }
}

/** 844: the layouts whose own scene is a pale one - dark words on the lower screen too. */
internal fun lowerGroundPale(layout: HomeLayout): Boolean = when (layout) {
    HomeLayout.AIRY -> true
    HomeLayout.LIVE -> Features.liveLight.state.value && !Features.liveArt.state.value
    HomeLayout.CHAN -> Features.chanLight.state.value && !Features.chanArt.state.value
    HomeLayout.HERO_TILES -> Features.heroTilesPale.state.value
    else -> false
}

/** 844: [layout] paints the whole main screen itself (its room, its sky, its board): that is what runs on below. */
internal fun lowerOwnRoom(layout: HomeLayout): Boolean = !styleArtBehind(layout) && when (layout) {
    HomeLayout.SHELF -> Features.shelfBackdrop.state.value
    HomeLayout.CHAN -> Features.chanLight.state.value
    HomeLayout.CIRCUIT -> Features.circuitBackdrop.state.value
    HomeLayout.HERO_TILES -> Features.heroTilesPale.state.value
    HomeLayout.LIVE -> Features.liveLight.state.value
    HomeLayout.CUBE -> Features.cubeBackdrop.state.value
    HomeLayout.CROSS, HomeLayout.GREENCORE, HomeLayout.MEMCARD, HomeLayout.CASEFLOW, HomeLayout.BOX, HomeLayout.STORAGE, HomeLayout.FILESELECT,
    HomeLayout.ORBIT, HomeLayout.AIRY, HomeLayout.NIGHT, HomeLayout.BLADES, HomeLayout.BUBBLES, HomeLayout.CAMERA, HomeLayout.PANELS,
    HomeLayout.MAGAZINE, HomeLayout.SHOP, HomeLayout.ARCADE, HomeLayout.TERMINAL -> true
    else -> false
}

internal val LOWER_DARK = Color(0xFF0E1014)
internal val LOWER_PALE = Color(0xFFF1F4F8)

/** 844: the rooms with a light of their own: white words need more shade on them than in the dark ones. */
private val LOWER_BRIGHT = setOf(HomeLayout.BUBBLES, HomeLayout.PANELS, HomeLayout.CAMERA, HomeLayout.CROSS, HomeLayout.MEMCARD, HomeLayout.STORAGE)

/** The ground of [layout]'s lower screen: its scene from the main screen, turned over at the seam, else the light of what is behind the home. */
@Composable
internal fun LowerGround(c: StyleCtx, layout: HomeLayout, look: LowerLook) {
    val pale = look.pale
    val base = if (pale) LOWER_PALE else LOWER_DARK
    val now = HomeGround.now
    val room = lowerOwnRoom(layout) && look.tone == null
    val scene = !room && look.tone == null && now.style == BackgroundStyle.ANIMATED && now.motif != null && now.colors != null
    BoxWithConstraints(Modifier.fillMaxSize().background(base).clipToBounds()) {
        if (room || scene) CompositionLocalProvider(LocalLiteEffects provides true, LocalSceneCovered provides true) {
            // (taller than the screen: what stands high up on the main screen - a moon, a name - stays out of the words down here)
            Box(Modifier.fillMaxWidth().requiredHeight(maxHeight * 1.7f).align(Alignment.TopCenter).offset(y = maxHeight * 0.35f).graphicsLayer { scaleY = -1f }) {
                if (room) StyleBackLayer(layout, null, null, androidx.compose.ui.unit.Dp(0f), androidx.compose.ui.unit.Dp(0f))
                else ThemeScene(now.motif!!, now.colors!!, Modifier.fillMaxSize())
            }
        } else {
            // the game's picture (or your wallpaper) ends at the main screen's foot; its light falls down here
            val g = c.game
            val from: Any? = if (look.tone != null) null else when (now.style) {
                BackgroundStyle.WALLPAPER -> now.wallpaper
                BackgroundStyle.BLACK -> if (styleArtBehind(layout)) g?.let { c.backdrop(it) } else null
                else -> g?.let { c.backdrop(it) }
            }
            val art = rememberArtPalette(from, from != null, waitMs = LOWER_REST_MS)
            val light = lowerLight(art?.takeIf { from != null }, look.tone ?: ShelfTheme.colors.background, pale)
            val shown by animateColorAsState(light, if (rememberAnimationsEnabled()) tween(320) else snap(), label = "lowerLight")
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to shown, 0.55f to lerp(shown, base, 0.62f), 1f to base)))
        }
        // (the words and keys stand on it: it steps back towards the foot, and a little at the top)
        if (room || scene) {
            // (the shade is the room's own colour gone dark, not a grey over it)
            val veil = if (pale) Color.White else when (layout) {
                HomeLayout.BUBBLES -> Color(0xFF062450); HomeLayout.STORAGE -> Color(0xFF0A1E40)
                HomeLayout.PANELS, HomeLayout.BLADES -> Color(0xFF06200A)
                else -> Color(0xFF06070A)
            }
            val (a, b, z) = if (pale) Triple(0.2f, 0.4f, 0.6f) else if (layout == HomeLayout.BUBBLES) Triple(0.6f, 0.62f, 0.72f) else if (layout in LOWER_BRIGHT) Triple(0.3f, 0.42f, 0.6f) else Triple(0f, 0.14f, 0.4f)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to veil.copy(alpha = a), 0.3f to veil.copy(alpha = b), 1f to veil.copy(alpha = z))))
        }
    }
}

/** 844 (pure): the light a picture throws on the lower screen: its deep ground tone with some of its accent, never brighter than words can stand on. */
internal fun lowerLight(art: ShelfColors?, theme: Color, pale: Boolean): Color {
    val own = art?.let { lerp(it.surface.copy(alpha = 1f), it.accent.copy(alpha = 1f), 0.30f) } ?: theme.copy(alpha = 1f)
    return if (pale) lerp(own, Color.White, 0.72f)
    else { var c = own; var n = 0; while (com.shelf.launcher.ui.theme.contrastRatio(Color.White, c) < 7f && n++ < 12) c = lerp(c, Color.Black, 0.16f); c }
}
