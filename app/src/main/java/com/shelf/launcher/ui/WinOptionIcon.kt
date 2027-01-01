package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

/** 922: the picture of an option on a game window's Options page - the page was a list of words in every style. Pure. */
internal fun winOptionIcon(label: String): ImageVector = when {
    label.startsWith("Remove from fav") -> Icons.Filled.Star
    label.startsWith("Add to fav") -> Icons.Filled.StarBorder
    label == "Music" -> Icons.Filled.MusicNote
    label == "Guide" -> Icons.Filled.MenuBook
    label == "Manual" -> Icons.Filled.AutoStories
    label.startsWith("Status") -> Icons.Filled.Flag
    label.startsWith("Collections") -> Icons.Filled.CollectionsBookmark
    label.startsWith("Refetch") -> Icons.Filled.Refresh
    label.startsWith("Achievement matching") -> Icons.Filled.Link
    label.contains("emulator", ignoreCase = true) -> Icons.Filled.SportsEsports
    label.startsWith("Use ") -> Icons.Filled.Image
    label.startsWith("Hide") -> Icons.Filled.VisibilityOff
    label.startsWith("Uninstall") || label.startsWith("Remove shortcut") || label.startsWith("Remove from library") -> Icons.Filled.Delete
    label.startsWith("App settings") -> Icons.Filled.Settings
    else -> Icons.Filled.Tune
}

/** The option's icon where the style has a place of its own for a mark (a round key, a sticker, a cube's face). */
@Composable
internal fun OptionGlyph(o: WinOption, ink: Color, size: Dp) = Icon(winOptionIcon(o.label), null, tint = ink, modifier = Modifier.size(size))

private val OPTION_ICON = 17.dp
private val OPTION_GAP = 10.dp

/** An option's name with its icon in front, in the style's own type; [OptionSub] is the line that explains it, under the name. */
@Composable
internal fun OptionName(
    o: WinOption, text: String, color: Color, fontSize: TextUnit, modifier: Modifier = Modifier, maxLines: Int = 1, fontWeight: FontWeight? = null,
    lineHeight: TextUnit = TextUnit.Unspecified, letterSpacing: TextUnit = TextUnit.Unspecified, fontFamily: FontFamily? = null, textAlign: TextAlign? = null,
    style: TextStyle = LocalTextStyle.current
) = Row(modifier, verticalAlignment = Alignment.CenterVertically) {
    OptionGlyph(o, color, OPTION_ICON)
    Spacer(Modifier.width(OPTION_GAP))
    WinFullText(text, color, fontSize, Modifier.weight(1f, fill = false), maxLines, fontWeight, lineHeight, letterSpacing, fontFamily, textAlign, style)
}

@Composable
internal fun OptionSub(
    text: String, color: Color, fontSize: TextUnit, modifier: Modifier = Modifier, maxLines: Int = 1, fontWeight: FontWeight? = null,
    lineHeight: TextUnit = TextUnit.Unspecified, fontFamily: FontFamily? = null, style: TextStyle = LocalTextStyle.current
) = WinFullText(text, color, fontSize, modifier.padding(start = OPTION_ICON + OPTION_GAP), maxLines, fontWeight, lineHeight, fontFamily = fontFamily, style = style)
