package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.ConsoleArt
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.NameBackdrop

/*
 * 956: the category's sign on the homes that don't name it themselves. It was one dark box with "All games" in it, the same on every
 * home - a sticker on the white ones. Now it is made like the status bar across from it ([statusLookFor]: the printed label of Case
 * stacks, the card's metal edge, the channel's pale pill), with the console's picture (or the filter's sign) and how many games there are.
 * Where that bar has no box, neither has the sign: a bar in the theme's colour and a shade that runs out into the art.
 *
 * Anything you picked yourself stays as you picked it ([signIsOwn]): a backing for the parts, this part's own style, a style for the names.
 */

/** 956 (pure): nothing was picked for the parts' backing or the names - the sign may look like its home. */
internal fun signIsOwn(backing: Features.PartBacking, styled: Boolean, names: NameBackdrop): Boolean =
    backing == Features.PartBacking.LAYOUT && !styled && names == NameBackdrop.NONE

/** 956 (pure): a bar hanging from the screen's edge has no edge to hang from here: a box of its own. */
internal fun StatusLook.asSign(): StatusLook = when (backing) {
    BarBacking.TOOLBAR, BarBacking.FACET -> copy(backing = BarBacking.CAPSULE, corner = 9.dp)
    else -> this
}

@Composable
internal fun CategorySign(
    layout: HomeLayout, stop: StyleStop, label: String, count: Int, pale: Boolean, maxWidth: Dp, modifier: Modifier = Modifier,
    /** Twin icons: no taller than the band it stands in. */
    lowBand: Boolean = false,
    /** Spotlight's corner beside its keys on a low screen, and any home with little room beside its clock: the name alone. */
    small: Boolean = false
) {
    val look = statusLookFor(layout, pale).asSign()
    val free = !look.boxed && look.backing != BarBacking.SEGMENTS
    val middle = layout == HomeLayout.CASEFLOW
    val ink = if (free) Color.White else look.ink
    val mark = if (look.accent == Color.Unspecified) accentOnDark() else look.accent
    val style = look.textStyle(LocalTextStyle.current)
    val d = LocalDensity.current
    val size = (if (small) 13.sp else if (look.caps || look.tracking > 0f) 14.sp else 16.sp).let { if (lowBand) it / d.fontScale.coerceAtLeast(1f) else it }
    Box(
        if (free) Modifier.drawBehind {
            // A shade that runs out into the picture: to the right, on Case flow to both sides.
            val dark = Color.Black
            drawRoundRect(
                if (middle) Brush.horizontalGradient(0f to Color.Transparent, 0.2f to dark.copy(alpha = 0.5f), 0.8f to dark.copy(alpha = 0.5f), 1f to Color.Transparent)
                else Brush.horizontalGradient(0f to dark.copy(alpha = 0.62f), 0.6f to dark.copy(alpha = 0.46f), 1f to Color.Transparent),
                cornerRadius = CornerRadius(if (middle) 0f else 4.dp.toPx())
            )
            if (!middle) drawRoundRect(mark, Offset.Zero, Size(3.dp.toPx(), this.size.height), CornerRadius(1.5.dp.toPx()))
        }.padding(start = if (middle) 16.dp else 12.dp, end = if (middle) 16.dp else 26.dp, top = 5.dp, bottom = 5.dp)
        else if (look.backing == BarBacking.SEGMENTS) Modifier.statusSegment(look).padding(horizontal = 4.dp, vertical = 2.dp)
        else Modifier.statusContainer(look).padding(start = 2.dp, end = if (look.corner >= 12.dp) 9.dp else 7.dp, top = 3.dp, bottom = 3.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!small) {
                val console = stop.platform?.takeIf { ConsoleArt.model(it) != null }
                Box(Modifier.size(if (console != null) 30.dp else 18.dp, 20.dp), contentAlignment = Alignment.Center) {
                    if (console != null) ConsolePicture(console, Modifier.size(30.dp, 20.dp), light = ink.luminance() > 0.5f)
                    else Icon(stop.icon, null, tint = mark, modifier = Modifier.size(17.dp))
                }
                Spacer(Modifier.width(7.dp))
            }
            FullText(look.cased(label), color = ink, fontSize = size, fontWeight = FontWeight.SemiBold, maxLines = 1, style = style,
                modifier = modifier.widthIn(max = minOf(420.dp, maxWidth)))
            if (!small && count > 0) {
                Spacer(Modifier.width(9.dp))
                Box(Modifier.size(1.dp, 13.dp).background(ink.copy(alpha = 0.3f)))
                Spacer(Modifier.width(8.dp))
                FullText("$count", color = if (free) ink.copy(alpha = 0.78f) else mark, fontSize = (size.value - 2f).sp, fontWeight = FontWeight.Medium, maxLines = 1, style = style)
            }
        }
    }
}
