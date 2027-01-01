package com.shelf.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.ui.theme.Ds
import com.shelf.launcher.ui.theme.ShelfTheme
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.shelf.launcher.ui.theme.legibleOn

/*
 * The achievement views (update 84). Per game: "Power cells" (Voltcap's own, the default), "Trophy list" (in the
 * manner of a console's trophy list: big badge, tier, rarity line, date, the description beside it), and the older
 * Badges wall / plain List. Across games (the Achievements screen): "Power cells", "Scorecards" (tiles with two
 * progress rings and the percentage, summary cards on top) and the plain list. Settings › Achievements and the chips
 * on each screen switch them.
 */

/** RetroAchievements has no tiers: one is made from the points (Gold 25+, Silver 10+, Bronze below). */
internal enum class AchTier(val label: String, val color: Color) {
    BRONZE("Bronze", Color(0xFFC07A4A)), SILVER("Silver", Color(0xFFB9C2CF)), GOLD("Gold", Color(0xFFE8BE48)), PLATINUM("Platinum", Color(0xFF9FD8F2));
    companion object {
        /** 831: without points (Steam) the tier comes from how few players have it. */
        fun of(a: RaAchievementDetail): AchTier = if (a.points != null || a.unlockPercent == null) of(a.points)
            else if (a.unlockPercent < 10f) GOLD else if (a.unlockPercent < 30f) SILVER else BRONZE
        fun of(points: Int?): AchTier = when {
            (points ?: 0) >= 25 -> GOLD
            (points ?: 0) >= 10 -> SILVER
            else -> BRONZE
        }
    }
}

/** How rare an achievement is, from the share of players who have it. */
internal enum class AchRarity(val label: String, val color: Color) {
    COMMON("Common", Color(0xFF9AA3AE)), UNCOMMON("Uncommon", Color(0xFF5FC27E)), RARE("Rare", Color(0xFF4FA3F0)),
    VERY_RARE("Very rare", Color(0xFFB07CF2)), ULTRA_RARE("Ultra rare", Color(0xFFF2C14E));
    companion object {
        fun of(pct: Float?): AchRarity? = when {
            pct == null -> null
            pct >= 50f -> COMMON
            pct >= 20f -> UNCOMMON
            pct >= 10f -> RARE
            pct >= 5f -> VERY_RARE
            else -> ULTRA_RARE
        }
    }
}

/** 851 (D746, Flip 2: grey "Common" on beige, 1.7 : 1): the rarity's colour as letters on this theme's panels - darker on a light one, itself on a dark one. */
@Composable
internal fun rarityInk(r: AchRarity): Color = ShelfTheme.colors.let { t -> androidx.compose.runtime.remember(r, t.surface, t.surfaceRaised) { rarityInkOn(r, t.surface, t.surfaceRaised) } }
internal fun rarityInkOn(r: AchRarity, surface: Color, raised: Color): Color = r.color.legibleOn(4.5f, listOf(surface, raised))

/**
 * 843 (D628): this colour as writing on the window it stands in - deepened on a pale one until it reads ([min]); [over]: a tint laid on
 * the window first. On a dark window it stays as it is.
 */
@Composable
internal fun Color.onWindow(min: Float = 4.5f, over: Color? = null): Color {
    val c = ShelfTheme.colors
    val grounds = listOfNotNull(c.surface, c.surfaceRaised, over?.compositeOver(c.surface))
    // (844: on a dark one only what can hardly be read is lightened - "Rare" on a lit row of the terminal's green)
    if (c.surface.luminance() <= 0.5f) return androidx.compose.runtime.remember(this, grounds) { if (grounds.all { com.shelf.launcher.ui.theme.contrastRatio(this, it) >= DARK_TONE }) this else legibleOn(DARK_TONE + 0.1f, grounds) }
    return androidx.compose.runtime.remember(this, min, grounds) { legibleOn(min + 0.1f, grounds) }
}

/** 844: how well a tone must read on a dark window before it is left alone (the row the D-pad is on is lighter by another step). */
internal const val DARK_TONE = 4.2f

private fun pctText(p: Float): String = when {
    p <= 0f -> "0%"
    p < 1f -> "<1%"
    p < 10f -> String.format(java.util.Locale.US, "%.1f%%", p)
    else -> String.format(java.util.Locale.US, "%.1f%%", p)
}

/** The moment it was unlocked, written as in its details ([achMoment]; 919: it was "18/5/2026" here and "18 May 2026" there). */
private fun earnedText(a: RaAchievementDetail): String? =
    achMoment((a.dateEarnedHardcore ?: a.dateEarned)?.takeIf { it.isNotBlank() }) // (831: Steam doesn't date every unlock)

/** Grey for achievements not unlocked yet — used everywhere a badge is drawn. */
internal val GreyMatrix = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })

// ---------------------------------------------------------------- across games (the Achievements screen)

/** One game in the Achievements screen's views. */
internal class HubGame(
    val title: String, val icon: String?, val console: String?, val earned: Int, val total: Int, val hardcore: Int,
    val mastered: Boolean, val isNew: Boolean, val onClick: () -> Unit
)

/** Summary on top of Scorecards: mastered games, total unlocked, unlocks this month (and their points). */
@Composable
internal fun ScorecardSummary(mastered: Int, unlocked: Int, monthCount: Int, monthPoints: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SummaryCard("100% Mastered", mastered.toString(), Icons.Filled.WorkspacePremium, Modifier.weight(1f))
        SummaryCard("Unlocked", unlocked.toString(), Icons.Filled.EmojiEvents, Modifier.weight(1f))
        SummaryCard("This month", "$monthCount  ·  $monthPoints pts", Icons.Filled.CalendarMonth, Modifier.weight(1.3f))
    }
}

@Composable
private fun SummaryCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Column(modifier.background(inkTint(0.06f)).padding(horizontal = 10.dp, vertical = 8.dp)) {
        Text(label, color = ShelfTheme.colors.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = ShelfTheme.colors.textPrimary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            FitText(value, color = ShelfTheme.colors.textPrimary, maxSize = 20.sp, minSize = 11.sp, maxLines = 1, fontWeight = FontWeight.Bold, slideWhenCut = true)
        }
    }
}

/** Scorecards: the game's icon at the left; its name, two rings (unlocked / hardcore) with their counts, the percentage. */
@Composable
internal fun ScorecardTile(g: HubGame, modifier: Modifier = Modifier) {
    val accent = Color(0xFFF07A2A)
    val frac = if (g.total > 0) g.earned.toFloat() / g.total else 0f
    val hc = if (g.total > 0) g.hardcore.toFloat() / g.total else 0f
    val shape = uiRounded(4.dp)
    Row(
        modifier.fillMaxWidth().height(96.dp).clip(shape).background(inkTint(0.06f)).shelfClickable(shape) { g.onClick() }
    ) {
        Box(Modifier.width(96.dp).fillMaxHeight().background(Color.Black.copy(alpha = 0.3f))) {
            Icon(Icons.Filled.EmojiEvents, null, tint = ShelfTheme.goldFill.copy(alpha = 0.8f), modifier = Modifier.size(26.dp).align(Alignment.Center))
            if (g.icon != null) AsyncImage(g.icon, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 8.dp)) {
            FitText(g.title, color = ShelfTheme.colors.textPrimary, maxSize = 14.sp, minSize = 9.sp, maxLines = 1, fontWeight = FontWeight.SemiBold, slideWhenCut = true)
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RingStat(frac, accent, Icons.Filled.EmojiEvents, "${g.earned}/${g.total}")
                Spacer(Modifier.width(8.dp))
                RingStat(hc, accent, Icons.Filled.Bolt, "HC ${g.hardcore}")
                Spacer(Modifier.weight(1f))
                FitText("${(frac * 100).toInt()}%", color = if (g.mastered) ShelfTheme.gold else ShelfTheme.colors.textPrimary, maxSize = 24.sp, minSize = 12.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun RingStat(frac: Float, color: Color, icon: androidx.compose.ui.graphics.vector.ImageVector, caption: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val ring = inkTint(0.12f)
        Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(ring, style = Stroke(4f))
                drawArc(color, -90f, 360f * frac.coerceIn(0f, 1f), false, style = Stroke(4f, cap = StrokeCap.Round))
            }
            Icon(icon, null, tint = ShelfTheme.colors.textPrimary, modifier = Modifier.size(15.dp))
        }
        Text(caption, color = ShelfTheme.textMuted, fontSize = 9.sp, maxLines = 1, softWrap = false)
    }
}

/** Power cells (across games): each game a battery that charges with its achievements; full and gold when mastered. */
@Composable
internal fun PowerGameCell(g: HubGame, modifier: Modifier = Modifier) {
    val accent = ShelfTheme.accent
    val frac = if (g.total > 0) g.earned.toFloat() / g.total else 0f
    val charge = if (g.mastered) ShelfTheme.gold else accent
    val fill = if (g.mastered) ShelfTheme.goldFill else accent
    val empty = inkTint(0.1f); val cap = inkTint(0.3f)
    val shape = uiRounded(18.dp)
    Row(
        modifier.fillMaxWidth().heightIn(min = 92.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)).clip(shape)
            .background(Brush.horizontalGradient(listOf(charge.copy(alpha = 0.16f), inkTint(0.04f))))
            .border(1.dp, charge.copy(alpha = 0.4f), shape)
            .shelfClickable(shape) { g.onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(52.dp).clip(uiRounded(12.dp)).background(Color.Black.copy(alpha = 0.3f))) {
            Icon(Icons.Filled.EmojiEvents, null, tint = ShelfTheme.goldFill.copy(alpha = 0.8f), modifier = Modifier.size(26.dp).align(Alignment.Center))
            if (g.icon != null) AsyncImage(g.icon, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FitText(g.title, color = ShelfTheme.colors.textPrimary, maxSize = 14.sp, minSize = 9.sp, maxLines = 2, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false), slideWhenCut = true)
                if (g.isNew) {
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.clip(uiRounded(50)).background(Ds.gold).padding(horizontal = 6.dp, vertical = 1.dp)) {
                        Text("NEW", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            g.console?.let { Text(it, color = ShelfTheme.textMuted, fontSize = 10.sp, maxLines = 1, softWrap = false) }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                // A battery of 10 cells.
                val empty = inkTint(0.1f); val cap = inkTint(0.3f)
                Canvas(Modifier.weight(1f).height(14.dp)) {
                    val cells = 10; val gap = 3f
                    val capW = 4f
                    val bw = size.width - capW - 2f
                    val cw = (bw - gap * (cells - 1)) / cells
                    for (i in 0 until cells) {
                        val f = ((frac * cells) - i).coerceIn(0f, 1f)
                        val x = i * (cw + gap)
                        drawRoundRect(empty, topLeft = Offset(x, 0f), size = Size(cw, size.height), cornerRadius = CornerRadius(3f))
                        if (f > 0f) drawRoundRect(fill, topLeft = Offset(x, 0f), size = Size(cw * f, size.height), cornerRadius = CornerRadius(3f))
                    }
                    drawRoundRect(cap, topLeft = Offset(bw + 2f, size.height * 0.3f), size = Size(capW, size.height * 0.4f), cornerRadius = CornerRadius(2f))
                }
                Spacer(Modifier.width(10.dp))
                Text("${g.earned}/${g.total}", color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                Spacer(Modifier.width(8.dp))
                Text("${(frac * 100).toInt()}%", color = charge.onWindow(over = charge.copy(alpha = 0.16f)), fontSize = 14.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
            }
        }
    }
}

/** Two columns where there's room, one on narrow screens. */
@Composable
internal fun <T> TwoColumns(items: List<T>, minColumn: Dp = 300.dp, gap: Dp = 8.dp, cell: @Composable (T, Int, Modifier) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val cols = if (maxWidth >= minColumn * 2 + gap) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            items.chunked(cols).forEachIndexed { line, row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    row.forEachIndexed { i, item -> cell(item, line * cols + i, Modifier.weight(1f)) }
                    if (row.size < cols) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
