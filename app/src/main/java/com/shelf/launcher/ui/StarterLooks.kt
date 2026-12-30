package com.shelf.launcher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.R
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.LayoutPresets
import com.shelf.launcher.ui.theme.ShelfTheme

/**
 * Update 903: the looks the first start offers, each a built-in preset with a picture of it on Voltcap's real home (invented games drawn by
 * tools/starter/covers.py, rendered by PresetHome848RoboTest with VOLTCAP_STARTER=1, 480 x 270). Few and clearly different; every other layout is
 * under "All layouts" and in Settings.
 */
internal object StarterLooks {
    class Look(val preset: String, val picture: Int, val name: String, val what: String)

    val all = listOf(
        Look("row_std", R.drawable.look_row_std, "Voltcap row", "One row, everything about the game above it"),
        Look("tile_home_cover", R.drawable.look_tile_home_cover, "Big cover", "The game you're on stands tall in the row"),
        Look("hub_std", R.drawable.look_hub_std, "Console hub", "The game's picture fills the screen"),
        Look("l_spot", R.drawable.look_l_spot, "Spotlight", "Small tiles, a lot of picture"),
        Look("cinema_std", R.drawable.look_cinema_std, "Cinema", "Rows of wide pictures, like a film library"),
        Look("arctic_std", R.drawable.look_arctic_std, "Arctic hub", "A menu at the side, your games in rows"),
        Look("l_grid", R.drawable.look_l_grid, "Cover wall", "Many covers at once"),
        Look("caseflow_std", R.drawable.look_caseflow_std, "Case flow", "Your games as real boxes, one in front"),
        Look("chan_std", R.drawable.look_chan_std, "Channel grid", "Light and calm, big friendly tiles")
    )

    /** The one that is on: the preset last put on, or the standard row a new Voltcap starts with. */
    fun inUse(active: String?, layout: HomeLayout): String? {
        val a = active?.let { id -> LayoutPresets.builtIns.firstOrNull { it.id == id } }
        return if (a != null && a.layout == layout) a.id else if (layout == HomeLayout.CLASSIC) "row_std" else null
    }
}

/** The looks as pictures, one press puts one on. Three beside each other, two on a narrow window or with large text. */
@Composable
internal fun StarterLookGrid(inUse: String?, busy: Boolean, onPick: (String) -> Unit) {
    val first = androidx.compose.runtime.remember { inUse ?: StarterLooks.all.first().preset } // (lit as the step opens)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val scale = androidx.compose.ui.platform.LocalDensity.current.fontScale
        val columns = if (maxWidth / scale.coerceAtLeast(1f) >= 480.dp) 3 else 2
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StarterLooks.all.chunked(columns).forEach { row ->
                Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { l -> LookTile(l, l.preset == inUse, Modifier.weight(1f).fillMaxHeight().then(if (l.preset == first) Modifier.initialFocus() else Modifier)) { if (!busy) onPick(l.preset) } }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun LookTile(l: StarterLooks.Look, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = uiRounded(12.dp)
    Column(
        modifier.semantics { selected = on }.shelfClickable(shape, filled = true /* the frame without its glow: that lay over the picture */, onClick = onClick).clip(shape)
            .background(if (on) ShelfTheme.accent.copy(alpha = 0.22f) else inkTint(0.07f)).padding(6.dp)
    ) {
        Image(painterResource(l.picture), null, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(uiRounded(8.dp)), contentScale = ContentScale.Crop)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text((if (on) "✓ " else "") + l.name, color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Text(l.what, Modifier.padding(start = 4.dp, end = 4.dp, bottom = 2.dp), color = ShelfTheme.textMuted, fontSize = 11.sp, lineHeight = 14.sp)
    }
}
