package com.shelf.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.perf.PerfSampler
import com.shelf.launcher.data.perf.PerfSnapshot
import com.shelf.launcher.ui.theme.ShelfTheme

/**
 * Keeps the sampler running only while [content] is on screen AND the host is
 * RESUMED (so a stopped activity or a screen that is off costs nothing).
 */
@Composable
internal fun WhileResumedSampling() {
    val context = LocalContext.current
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(owner) {
        var held = false
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> if (!held) { PerfSampler.acquire(context); held = true }
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> if (held) { PerfSampler.release(); held = false }
                else -> {}
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            if (held) { PerfSampler.release(); held = false }
        }
    }
}

/**
 * The second-screen Performance page: larger live readouts and 60 s sparklines.
 * (922: the six tiles fill the page - they stood in its upper half with an empty middle each. Every one has its sign, a bar where the
 * reading is a part of something whole, and what this device doesn't let Voltcap read says so quietly instead of a big "n/a".)
 */
@Composable
fun PerfPage(modifier: Modifier = Modifier) {
    WhileResumedSampling()
    val s by PerfSampler.snapshot.collectAsState()
    PerfTiles(s, modifier)
}

@Composable
internal fun PerfTiles(s: PerfSnapshot, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth().padding(12.dp)) {
        // (As high as the page: its own height, or - in the page's scroll - the least it asks for. Large text makes them higher and it scrolls.)
        val least = with(LocalDensity.current) { 80.sp.toDp() } + 24.dp + 34.dp
        val page = if (maxHeight == Dp.Infinity) minHeight else maxHeight
        val tileH = maxOf((page - 10.dp - if (s.fps == null) 84.dp else 0.dp) / 2, least)
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth().height(tileH), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // (Update 112: with no game running the screen's own rate, its note under it.)
                Tile("FPS", Icons.Filled.Speed, s.fps?.let { "${Math.round(it)}" }, if (s.fps != null && s.fpsNote != null) s.fpsNote else s.frameMs?.let { "%.1f ms / frame".format(it) }, s.fpsHistory, null, Modifier.weight(1f))
                Tile(
                    "CPU", Icons.Filled.Memory, s.cpuMaxMhz?.let { "$it MHz" },
                    listOfNotNull(s.cpuAvgMhz?.let { "avg $it MHz" }, s.cpuPercent?.let { "$it%" }).joinToString(" · ").ifEmpty { null },
                    s.cpuHistory, s.cpuPercent?.let { it / 100f }, Modifier.weight(1f)
                )
                Tile(
                    "GPU", Icons.Filled.ViewInAr, s.gpuPercent?.let { "$it%" } ?: s.gpuMhz?.let { "$it MHz" },
                    if (s.gpuPercent != null) s.gpuMhz?.let { "$it MHz" } else null,
                    s.gpuHistory, s.gpuPercent?.let { it / 100f }, Modifier.weight(1f)
                )
            }
            Row(Modifier.fillMaxWidth().height(tileH), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val used = s.ramUsedMb
                val total = s.ramTotalMb
                Tile(
                    "RAM", Icons.Filled.Storage,
                    if (used != null && total != null) "%.1f / %.1f GB".format(used / 1024f, total / 1024f) else null,
                    if (used != null && total != null && total > 0) "${Math.round(used * 100f / total)}% in use" else null,
                    emptyList(), if (used != null && total != null && total > 0) used.toFloat() / total else null, Modifier.weight(1f)
                )
                Tile("Temp", Icons.Filled.Thermostat, s.socTempC?.let { "%.0f°C".format(it) }, s.batteryTempC?.let { "battery %.0f°C".format(it) }, emptyList(), null, Modifier.weight(1f))
                Tile(
                    "Power", Icons.Filled.Bolt, s.powerW?.let { "~%.1f W".format(it) },
                    if (s.powerW != null) (if (s.charging == true) "approx., charging" else "approx.") else null,
                    emptyList(), null, Modifier.weight(1f)
                )
            }
            if (s.fps == null) {
                s.fpsNote?.let { Text(it, color = ShelfTheme.textMuted, fontSize = 11.sp) }
                    ?: Text("FPS can't be read right now.", color = ShelfTheme.textMuted, fontSize = 11.sp)
                FpsWhyNa()
            }
        }
    }
}

/** One reading, [value] null while this device doesn't give it. [part]: how full its bar is, where it is a part of something whole. */
@Composable
private fun Tile(label: String, icon: ImageVector, value: String?, sub: String?, history: List<Float>, part: Float?, modifier: Modifier) {
    val shape = RoundedCornerShape(14.dp)
    val line = history.count { !it.isNaN() } > 1
    val quiet = value == null
    Box(modifier.fillMaxHeight().clip(shape).background(ShelfTheme.colors.surfaceRaised)) {
        // (The sign again, large and faint, where the tile has nothing to draw: no blank lower half.)
        if (!line) Icon(icon, null, tint = ShelfTheme.accent.copy(alpha = if (quiet) 0.07f else 0.13f), modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).fillMaxHeight(0.5f).aspectRatio(1f))
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = if (quiet) ShelfTheme.textMuted else ShelfTheme.accent, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(label, color = ShelfTheme.textMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            // (749a, rule 11: shown whole - readable size, then a slide. The sub line reserves its two lines so all six tiles stay one size.)
            if (value == null) FullText("Not available on this device", color = ShelfTheme.textMuted, fontSize = 12.sp, maxLines = 2, reserve = false, modifier = Modifier.padding(top = 4.dp))
            else {
                FullText(value, color = ShelfTheme.colors.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, reserve = false)
                FullText(sub ?: " ", color = ShelfTheme.textMuted, fontSize = 11.sp, maxLines = 2, reserve = true)
            }
            Spacer(Modifier.height(6.dp))
            if (line) Sparkline(history, Modifier.fillMaxWidth().weight(1f)) else Spacer(Modifier.weight(1f))
            if (part != null) {
                Spacer(Modifier.height(6.dp))
                VoltProgressBar(part.coerceIn(0f, 1f), Modifier.fillMaxWidth())
            }
        }
    }
}

/** 60-second line; gaps (NaN) break the line. */
@Composable
private fun Sparkline(values: List<Float>, modifier: Modifier) {
    val color = ShelfTheme.accent
    Canvas(modifier) {
        val real = values.filter { !it.isNaN() }
        if (real.size < 2) return@Canvas
        val lo = real.min()
        val hi = real.max()
        val range = (hi - lo).takeIf { it > 0f } ?: 1f
        val stepX = size.width / 59f
        val offset = 60 - values.size
        val path = Path()
        var pen = false
        values.forEachIndexed { i, v ->
            if (v.isNaN()) { pen = false; return@forEachIndexed }
            val x = (offset + i) * stepX
            val y = size.height - (v - lo) / range * size.height * 0.9f - size.height * 0.05f
            if (!pen) { path.moveTo(x, y); pen = true } else path.lineTo(x, y)
        }
        // (922: a soft fill under the line - the line alone was lost in a tall tile.)
        if (values.none { it.isNaN() }) {
            val fill = Path().apply { addPath(path); lineTo((offset + values.size - 1) * stepX, size.height); lineTo(offset * stepX, size.height); close() }
            drawPath(fill, androidx.compose.ui.graphics.Brush.verticalGradient(listOf(color.copy(alpha = 0.28f), Color.Transparent)))
        }
        drawPath(path, color, style = Stroke(width = 2.dp.toPx()))
    }
}
