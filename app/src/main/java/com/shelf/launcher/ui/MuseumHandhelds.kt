package com.shelf.launcher.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.Features
import com.shelf.launcher.museum.Handheld
import com.shelf.launcher.museum.HandheldColour
import com.shelf.launcher.ui.theme.ShelfTheme

/**
 * 958 (owner, 2 Jan 2027: your real handheld in the museum's middle, picking it up is a way back; in every colour it is made in): the words and keys while you stand at its table.
 * The D-pad goes through its colours, A picks it up, B steps back. With a finger: tap it, its dots, or the buttons.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HandheldTable(
    held: Handheld, colour: HandheldColour, /** it is on its way to your eyes: nothing to press any more. */ taken: Boolean,
    onStep: (Int) -> Unit, onColour: (HandheldColour) -> Unit, onTake: () -> Unit, onBack: () -> Unit, onTap: (Float, Float, Float) -> Unit
) {
    val next by rememberUpdatedState(onStep); val tap by rememberUpdatedState(onTap)
    Box(Modifier.fillMaxSize().onPreviewKeyEvent { e ->
        val step = when (e.key) { Key.DirectionLeft, Key.DirectionUp -> -1; Key.DirectionRight, Key.DirectionDown -> 1; else -> return@onPreviewKeyEvent false }
        if (e.type == KeyEventType.KeyDown && !taken) next(step)
        true
    }) {
        Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { p -> tap(p.x / size.width * 2f - 1f, 1f - p.y / size.height * 2f, size.width.toFloat() / size.height) } })
        if (!taken) Column(
            Modifier.align(Alignment.BottomCenter).padding(12.dp).widthIn(max = 620.dp).clip(uiRounded(18.dp)).background(Color(0xCC0B0E16)).padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(6.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.Start) {
                    FullText(held.full, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, reserve = false)
                    FullText(colour.name, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp, reserve = false)
                }
                ColourDots(held, colour, Color.White, onColour)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Chip("Pick it up: back to Voltcap", modifier = Modifier.initialFocus()) { onTake() }
                // (The controller has B for it, and the D-pad belongs to the colours.)
                Chip("Step back", accent = false) { onBack() }
            }
            KeyHints("◀ ▶" to "Colour", "A" to "Pick it up", "B" to "Step back")
        }
    }
}

/** Every colour your handheld is made in. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColourDots(held: Handheld, colour: HandheldColour, ring: Color, onColour: (HandheldColour) -> Unit) = FlowRow(horizontalArrangement = Arrangement.spacedBy(2.dp)) { held.colours.forEach { c -> Dot(c, c == colour, ring) { onColour(c) } } }

/** 958: in the museum's settings: which handheld is yours (told by itself where Voltcap knows it) and its colour. */
@Composable
internal fun YourHandheldCard() {
    val own = androidx.compose.runtime.remember { Handheld.own(com.shelf.launcher.museum.Handhelds.device) }; val picked = Features.museumHeld.state.value
    val held = Handheld.mine(picked, com.shelf.launcher.museum.Handhelds.device); val kept = Features.museumColours.state.value
    ShelfCard {
        SectionLabel("Your handheld")
        if (own == null) {
            MutedNote("This one isn't in the museum yet. Pick one to put on the table in the entrance hall, or none.")
            Spacer(Modifier.height(4.dp))
            ChipFlow { Chip("None", accent = held == null) { Features.museumHeld.value = "" }; Handheld.values().forEach { h -> Chip(h.full, accent = h == held) { Features.museumHeld.value = h.name } } }
        }
        if (held != null) {
            val c = Handheld.colour(held, kept)
            Column { FullText(held.full, color = ShelfTheme.colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, reserve = false); FullText("Colour: " + c.name, color = ShelfTheme.colors.textMuted, fontSize = 13.sp, reserve = false) }
            ColourDots(held, c, ShelfTheme.colors.textPrimary) { Features.museumColours.value = Handheld.keep(held, it, kept) }
        }
    }
}

/** One colour: round, two halves for a two-coloured one, with a ring when it is the one it wears. */
@Composable
private fun Dot(c: HandheldColour, on: Boolean, ring: Color, onClick: () -> Unit) {
    Box(Modifier.size(36.dp).clip(CircleShape).shelfClickable(CircleShape) { onClick() }.semantics { contentDescription = c.name }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(22.dp).then(if (on) Modifier.border(2.dp, ring, CircleShape) else Modifier.border(1.dp, Color.Gray.copy(alpha = 0.6f), CircleShape)).padding(if (on) 4.dp else 1.dp)) {
            drawCircle(Color(c.dot)); c.dot2?.let { d -> clipRect(left = size.width / 2) { drawCircle(Color(d)) } }
        }
    }
}

/** 958: Start: the small menu, the way back first. */
@Composable
internal fun MuseumMenu(walks: Boolean, held: Handheld?, onLeave: () -> Unit, onHandheld: () -> Unit, onMap: () -> Unit, onLook: () -> Unit, onBack: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).pointerInput(Unit) { detectTapGestures { onBack() } }, contentAlignment = Alignment.Center) {
        Column(
            Modifier.padding(16.dp).widthIn(max = 380.dp).clip(uiRounded(22.dp)).background(ShelfTheme.colors.surface).pointerInput(Unit) { detectTapGestures { } }.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                WholeWordsText("Museum", color = ShelfTheme.colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                CloseButton(onBack)
            }
            MenuRow(Icons.AutoMirrored.Filled.ArrowBack, "Go back", "To Voltcap", focusFirst = true) { onLeave() }
            if (walks && held != null) MenuRow(Icons.Filled.SportsEsports, held.full, "Yours, in the entrance hall: its colour, and pick it up") { onHandheld() }
            MenuRow(Icons.Filled.Map, if (walks) "Map" else "Exhibits", if (walks) "Every room and every exhibit" else "All of them as a list") { onMap() }
            MenuRow(Icons.Filled.Palette, "Look", "Rooms, Volt, how it is drawn") { onLook() }
        }
    }
}

/** What Voltcap's home shows right now, for your handheld's screen; null where Android gives no picture of it. */
internal suspend fun homePicture(activity: android.app.Activity?): Bitmap? {
    if (activity == null || android.os.Build.VERSION.SDK_INT < 26) return null
    val view = activity.window?.peekDecorView() ?: return null; if (view.width <= 0 || view.height <= 0) return null
    val k = (1280f / view.width).coerceAtMost(1f)
    val b = Bitmap.createBitmap((view.width * k).toInt().coerceAtLeast(1), (view.height * k).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
    // (Android makes it the bitmap's size itself. It may refuse, when the window has nothing on the screen.)
    val ok = kotlinx.coroutines.suspendCancellableCoroutine { c ->
        runCatching { android.view.PixelCopy.request(activity.window, b, { r -> if (c.isActive) c.resumeWith(Result.success(r == android.view.PixelCopy.SUCCESS)) }, android.os.Handler(android.os.Looper.getMainLooper())) }
            .onFailure { if (c.isActive) c.resumeWith(Result.success(false)) }
    }
    return b.takeIf { ok }
}
