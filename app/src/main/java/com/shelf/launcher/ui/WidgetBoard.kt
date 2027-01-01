package com.shelf.launcher.ui

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.NowPlaying
import com.shelf.launcher.ui.theme.ShelfTheme

/**
 * The Widget Board: a page of the second screen with built-in widgets (Now Playing, System Stats, Screen
 * Mirror) and widgets from any other Android app, hosted with Android's own AppWidgetHost. Which ones, and in
 * what order, is Features.widgetBoardItems: "builtin:NOW_PLAYING", "builtin:SYSTEM_STATS", "builtin:SCREEN_MIRROR",
 * "app:<appWidgetId>". Other apps' widgets are added from the main screen (Settings › Appearance › Second screen
 * tools) because Android asks permission there; the board itself is touch.
 */
object WidgetBoardItems {
    const val NOW_PLAYING = "builtin:NOW_PLAYING"
    const val SYSTEM_STATS = "builtin:SYSTEM_STATS"
    const val SCREEN_MIRROR = "builtin:SCREEN_MIRROR"
    /** Update 299: the volume mixer (MixerActivity / AppMixer) as a widget. */
    const val VOLUME_MIXER = "builtin:VOLUME_MIXER"
    /** Update 348: the volume of the app on each screen (SoundPerScreenWidget). */
    const val SOUND_SCREENS = "builtin:SOUND_SCREENS"
    /** 930: the play calendar: days in a row and the month (CalendarWidget). */
    const val CALENDAR = "builtin:CALENDAR"

    /** Update 299: the built-in widgets, in the order they're offered. */
    val BUILTINS = listOf(NOW_PLAYING to "Now Playing", CALENDAR to "Play calendar", SYSTEM_STATS to "System Stats", SCREEN_MIRROR to "Screen Mirror", VOLUME_MIXER to "Volume Mixer", SOUND_SCREENS to "Sound per screen")

    fun list(): List<String> = Features.widgetBoardItems.value.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    fun set(items: List<String>) { Features.widgetBoardItems.value = items.distinct().joinToString(",") }
    fun add(item: String) { if (item !in list()) set(list() + item) }
    fun remove(item: String) { set(list() - item); setSize(item, null) }

    // ---- Update 299: each widget's size (Features.widgetBoardSizes) ----
    fun parseSizes(raw: String): Map<String, WidgetSize> = raw.split(';').mapNotNull { e ->
        val k = e.substringBefore('=', "").trim(); val v = e.substringAfter('=', "").trim()
        val sz = WidgetSize.entries.firstOrNull { it.name == v }
        if (k.isEmpty() || sz == null) null else k to sz
    }.toMap()
    fun encodeSizes(m: Map<String, WidgetSize>): String =
        m.filter { it.value != WidgetSize.NORMAL }.entries.joinToString(";") { "${it.key}=${it.value.name}" }
    fun sizeOf(item: String): WidgetSize = parseSizes(Features.widgetBoardSizes.value)[item] ?: WidgetSize.NORMAL
    /** [size] null (or NORMAL): back to the default size. */
    fun setSize(item: String, size: WidgetSize?) {
        val m = parseSizes(Features.widgetBoardSizes.value).toMutableMap()
        if (size == null || size == WidgetSize.NORMAL) m.remove(item) else m[item] = size
        val enc = encodeSizes(m)
        if (enc != Features.widgetBoardSizes.value) Features.widgetBoardSizes.value = enc
    }
    /** [item] moved to [to] (an index in the list as it is). */
    fun moveTo(order: List<String>, item: String, to: Int): List<String> {
        val i = order.indexOf(item)
        if (i < 0) return order
        val l = order.toMutableList()
        l.add(to.coerceIn(0, l.size - 1), l.removeAt(i))
        return l
    }
    fun move(item: String, by: Int) {
        val l = list().toMutableList()
        val i = l.indexOf(item)
        if (i < 0) return
        val j = (i + by).coerceIn(0, l.size - 1)
        l.add(j, l.removeAt(i))
        set(l)
    }
}

/** Update 299: a Widget Board widget's size: its height, and EXPANDED takes the whole row. */
enum class WidgetSize(val label: String, val heightDp: Int) {
    COMPACT("Compact", 112), NORMAL("Normal", 190), EXPANDED("Expanded", 300);
    fun next(allowed: List<WidgetSize>): WidgetSize = allowed.getOrNull((allowed.indexOf(this) + 1) % allowed.size.coerceAtLeast(1)) ?: this
}

/** One AppWidgetHost for the whole app (Android wants a stable host id). */
object AppWidgets {
    private const val HOST_ID = 0x564F
    private var host: AppWidgetHost? = null

    fun host(context: Context): AppWidgetHost =
        host ?: AppWidgetHost(context.applicationContext, HOST_ID).also { host = it }

    /**
     * The host is shared by every board (the home second screen and the in-game companion). Each board used to start
     * and stop it on its own, so the home board leaving as a game started switched the companion's widgets off.
     * Listening now lasts while at least one board wants it (main thread only).
     */
    private var listeners = 0

    fun startListening(context: Context) {
        if (listeners++ == 0) runCatching { host(context).startListening() }
    }

    fun stopListening(context: Context) {
        if (listeners > 0 && --listeners == 0) runCatching { host(context).stopListening() }
    }

    fun manager(context: Context): AppWidgetManager = AppWidgetManager.getInstance(context.applicationContext)

    /** Every widget the installed apps offer, by app name. */
    fun providers(context: Context): List<Pair<String, AppWidgetProviderInfo>> {
        val pm = context.packageManager
        return runCatching {
            manager(context).installedProviders.map { info ->
                val app = runCatching { pm.getApplicationLabel(pm.getApplicationInfo(info.provider.packageName, 0)).toString() }.getOrDefault(info.provider.packageName)
                val label = runCatching { info.loadLabel(pm) }.getOrNull().orEmpty().ifBlank { "Widget" }
                "$app · $label" to info
            }.sortedBy { it.first.lowercase() }
        }.getOrDefault(emptyList())
    }

    fun delete(context: Context, id: Int) { runCatching { host(context).deleteAppWidgetId(id) } }

    /**
     * Update 299: the sizes another app's widget [id] allows on the board — its own limits (resize mode, smallest and,
     * from Android 12, largest height). NORMAL (the board's size before 299) is always kept.
     */
    fun allowedSizes(context: Context, id: Int): List<WidgetSize> {
        val info = runCatching { manager(context).getAppWidgetInfo(id) }.getOrNull() ?: return listOf(WidgetSize.NORMAL)
        val d = context.resources.displayMetrics.density
        val vertical = info.resizeMode and AppWidgetProviderInfo.RESIZE_VERTICAL != 0
        if (!vertical) return listOf(WidgetSize.NORMAL)
        val minDp = ((info.minResizeHeight.takeIf { it > 0 } ?: info.minHeight) / d)
        val maxDp = if (android.os.Build.VERSION.SDK_INT >= 31 && info.maxResizeHeight > 0) info.maxResizeHeight / d else Float.MAX_VALUE
        return WidgetSize.entries.filter { it == WidgetSize.NORMAL || (it.heightDp >= minDp && it.heightDp <= maxDp) }
    }
}

/** The tile the controller moves to from tile [i] with ▲ (dir 2) or ▼ (dir 3) on a board of [size] tiles in [cols] columns; null at the edge. */
internal fun boardPadStep(i: Int, size: Int, cols: Int, dir: Int): Int? {
    if (i !in 0 until size) return null
    val c = cols.coerceAtLeast(1)
    return when (dir) {
        3 -> (i + c).takeIf { it < size } ?: (size - 1).takeIf { it / c > i / c }
        2 -> (i - c).takeIf { it >= 0 }
        else -> null
    }
}

/** Update 299: the sizes [item] may take (built-ins: all three). */
internal fun allowedSizesOf(context: Context, item: String): List<WidgetSize> =
    if (item.startsWith("app:")) item.removePrefix("app:").toIntOrNull()?.let { AppWidgets.allowedSizes(context, it) } ?: listOf(WidgetSize.NORMAL)
    else WidgetSize.entries

/** 933 (pure): the place of a widget that has just been added ([before] to [now]); null when none was. */
internal fun boardNewest(before: List<String>, now: List<String>): Int? =
    if (now.size != before.size + 1) null else now.indexOfFirst { it !in before }.takeIf { it >= 0 }

/** The page. */
@Composable
internal fun WidgetBoardPage(
    nowPlaying: NowPlaying?,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    modifier: Modifier = Modifier,
    /** 930: opens the play calendar on the main screen. */
    onCalendar: () -> Unit = {}
) {
    com.shelf.launcher.Breadcrumbs.mark("WidgetBoardPage")
    val context = LocalContext.current
    val raw = Features.widgetBoardItems.state.value
    val items = remember(raw) { raw.split(',').map { it.trim() }.filter { it.isNotEmpty() } }
    val sizesRaw = Features.widgetBoardSizes.state.value
    val sizes = remember(sizesRaw) { WidgetBoardItems.parseSizes(sizesRaw) }
    var editing by remember { mutableStateOf(false) }
    // Update 299: the editor — the widget picked (touch, or the controller's focus), the one being dragged and the order
    // while dragging (saved when it's let go, so nothing is written on every step).
    var selected by remember { mutableStateOf<String?>(null) }
    var dragId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var order by remember { mutableStateOf(items) }
    LaunchedEffect(items) { if (dragId == null) order = items }
    LaunchedEffect(editing) { if (!editing) { selected = null; dragId = null } }
    val gridState = rememberLazyGridState()
    // (933: a widget just added stands at the board's end, often below the fold - the press seemed to do nothing. The board goes to it.)
    var known by remember { mutableStateOf(items) }
    LaunchedEffect(items) {
        val fresh = boardNewest(known, items); known = items
        if (fresh != null) { repeat(2) { androidx.compose.runtime.withFrameNanos { } }; gridState.animateScrollToItem(fresh) }
    }
    val padScope = androidx.compose.runtime.rememberCoroutineScope()
    // The controller (SecondPad) steps tile to tile with ▲ ▼, scrolling the board to the next one: a widget below the
    // fold (another app's, which can't take focus itself) used to be unreachable, the dock being the nearest thing below.
    fun cardMove(id: String, dir: Int): Boolean {
        val i = order.indexOf(id)
        val cols = gridState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == i }
            ?.let { cur -> gridState.layoutInfo.visibleItemsInfo.count { it.row == cur.row } } ?: 1
        val to = boardPadStep(i, order.size, cols, dir) ?: return false
        padScope.launch { gridState.animateScrollToItem(to) }
        SecondPad.focus("wb-card-${order[to]}")
        return true
    }
    val inputMode = androidx.compose.ui.platform.LocalInputModeManager.current
    // Widgets from other apps only update while the host listens.
    DisposableEffect(Unit) {
        AppWidgets.startListening(context)
        onDispose { AppWidgets.stopListening(context) }
    }
    Column(modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Widgets", color = ShelfTheme.colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Chip(if (editing) "Done" else "Edit", accent = editing, modifier = Modifier.padTarget("wb-edit") { editing = !editing }) { editing = !editing }
        }
        // (Update 299: the built-ins not on the board yet, added from the board itself while editing.)
        // (Shown while no widget is picked; picking one shows its tools in this place instead — room is short below.)
        if (editing && selected?.takeIf { it in order } == null) {
            val missing = WidgetBoardItems.BUILTINS.filter { it.first !in items }
            if (missing.isNotEmpty()) Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Add:", color = ShelfTheme.textMuted, fontSize = 12.sp)
                missing.forEach { (id, label) -> Chip("+ $label", accent = false, modifier = Modifier.padTarget("wb-add-$id") { WidgetBoardItems.add(id); selected = id }) { WidgetBoardItems.add(id); selected = id } }
            }
        }
        // (Update 299: the picked widget's tools sit here, above the board — always in view, whatever the widget's size
        // on the small lower screen.)
        val sel = selected?.takeIf { editing && it in order }
        if (sel != null) {
            val index = order.indexOf(sel)
            val name = WidgetBoardItems.BUILTINS.firstOrNull { it.first == sel }?.second
                ?: sel.removePrefix("app:").toIntOrNull()?.let { wid -> runCatching { AppWidgets.manager(context).getAppWidgetInfo(wid)?.loadLabel(context.packageManager) }.getOrNull() }
                ?: "Widget"
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                // (Update 454, D83 / rule 11: the widget's whole name — readable smaller, then a slow slide; never "…".)
                FullText(name.toString(), color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f))
                WidgetEditBar(
                    sel, index, order.size, sizes[sel] ?: WidgetSize.NORMAL, allowedSizesOf(context, sel), Modifier,
                    onMove = { by -> order = WidgetBoardItems.moveTo(order, sel, index + by); WidgetBoardItems.set(order) },
                    onSize = { WidgetBoardItems.setSize(sel, it) },
                    onReset = { WidgetBoardItems.setSize(sel, null) },
                    onRemove = {
                        if (sel.startsWith("app:")) sel.removePrefix("app:").toIntOrNull()?.let { AppWidgets.delete(context, it) }
                        WidgetBoardItems.remove(sel); selected = null
                    }
                )
            }
        } else if (editing && order.isNotEmpty() && WidgetBoardItems.BUILTINS.all { it.first in items }) {
            Text("Tap a widget to size, move or remove it; drag its handle to move it.", color = ShelfTheme.textMuted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
        }
        if (order.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (editing) "Add a widget above." else "No widgets yet. Tap Edit to add some, or Settings › Screens › Second screen tools.",
                    color = ShelfTheme.textMuted, fontSize = 13.sp
                )
            }
        } else {
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
            // (Expanded never taller than the board's own room: the Thor's lower screen shows ~225 dp of it.)
            val viewH = maxHeight
            // (922: one or two widgets left the lower half of the page empty: a quiet place that says more fit here, one press from adding them.)
            val cols = ((maxWidth + 10.dp) / 270.dp).toInt().coerceAtLeast(1)
            val spare = viewH - widgetBoardHeight(order.map { sizes[it] ?: WidgetSize.NORMAL }, cols).dp - 10.dp
            LazyVerticalGrid(
                columns = GridCells.Adaptive(260.dp),
                state = gridState,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Update 112: every widget the same size. Update 299: each its own size (compact / normal / expanded,
                // expanded the whole row), set in the editor and kept.
                itemsIndexed(
                    order, key = { _, id -> id },
                    span = { _, id -> GridItemSpan(if ((sizes[id] ?: WidgetSize.NORMAL) == WidgetSize.EXPANDED) maxLineSpan else 1) }
                ) { _, id ->
                    val size = sizes[id] ?: WidgetSize.NORMAL
                    val dragging = dragId == id
                    val isSel = editing && (selected == id || dragging)
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        Modifier
                            .then(if (dragging) Modifier.zIndex(2f).graphicsLayer { translationX = dragOffset.x; translationY = dragOffset.y; scaleX = 1.03f; scaleY = 1.03f } else Modifier.animateItem())
                            .fillMaxWidth()
                            .height(if (size == WidgetSize.EXPANDED) minOf(size.heightDp.dp, viewH) else size.heightDp.dp)
                            .clip(shape)
                            .then(if (editing) Modifier else Modifier.padTarget("wb-card-$id", onMove = { d -> cardMove(id, d) }) { if (id == WidgetBoardItems.CALENDAR) onCalendar() })
                            .background(ShelfTheme.colors.surface.copy(alpha = 0.78f))
                            .then(
                                if (editing) Modifier.border(if (isSel) 3.dp else 1.5.dp, if (isSel) ShelfTheme.accent else Color.White.copy(alpha = 0.35f), shape)
                                else Modifier
                            )
                    ) {
                        when {
                            id == WidgetBoardItems.NOW_PLAYING -> NowPlayingWidget(nowPlaying, onPlayPause, onNext, onPrevious, size)
                            id == WidgetBoardItems.SYSTEM_STATS -> SystemStatsWidget(size)
                            id == WidgetBoardItems.SCREEN_MIRROR -> ScreenMirrorWidget(Modifier.fillMaxSize())
                            id == WidgetBoardItems.VOLUME_MIXER -> VolumeMixerWidget(size)
                            id == WidgetBoardItems.SOUND_SCREENS -> SoundPerScreenWidget(size)
                            id == WidgetBoardItems.CALENDAR -> CalendarWidget(size, onCalendar)
                            id.startsWith("app:") -> id.removePrefix("app:").toIntOrNull()?.let { AppWidgetView(it) }
                        }
                        if (editing) {
                            // While editing, the widget itself doesn't take taps (no volume moved by accident): a tap — or
                            // the controller's focus — picks it; a second tap lets it go.
                            var focused by remember { mutableStateOf(false) }
                            Box(
                                Modifier.fillMaxSize()
                                    .background(Color.Black.copy(alpha = if (isSel) 0.10f else 0.22f))
                                    .pointerInput(id) { detectTapGestures { selected = if (selected == id) null else id } }
                                    .padTarget("wb-tile-$id") { selected = if (selected == id) null else id }
                                    // (Picked by focus only when the controller moved it there: a widget moved by touch
                                    // could otherwise hand the pick to whichever one took its old place.)
                                    .onFocusChanged { focused = it.isFocused; if (it.isFocused && inputMode.inputMode == androidx.compose.ui.input.InputMode.Keyboard) selected = id }
                                    .focusable()
                                    .focusRing(focused, shape)
                            )
                            // The drag handle (top middle, clear of the widgets' own corner keys): drag it to put the
                            // widget elsewhere.
                            Box(
                                Modifier.align(Alignment.TopCenter).padding(4.dp).size(width = 56.dp, height = 36.dp).clip(RoundedCornerShape(50))
                                    .background(if (dragging) ShelfTheme.accent else Color.Black.copy(alpha = 0.55f))
                                    .pointerInput(id) {
                                        detectDragGestures(
                                            onDragStart = { dragId = id; selected = id; dragOffset = Offset.Zero },
                                            onDrag = { change, amount ->
                                                change.consume()
                                                dragOffset += amount
                                                val vis = gridState.layoutInfo.visibleItemsInfo
                                                val me = vis.firstOrNull { it.key == id } ?: return@detectDragGestures
                                                val cx = me.offset.x + me.size.width / 2f + dragOffset.x
                                                val cy = me.offset.y + me.size.height / 2f + dragOffset.y
                                                val over = vis.firstOrNull { it.key != id && cx >= it.offset.x && cx <= it.offset.x + it.size.width && cy >= it.offset.y && cy <= it.offset.y + it.size.height }
                                                if (over != null) {
                                                    val to = order.indexOf(over.key as String)
                                                    if (to >= 0) {
                                                        order = WidgetBoardItems.moveTo(order, id, to)
                                                        // (It takes that one's place: kept under the finger.)
                                                        dragOffset += Offset((me.offset.x - over.offset.x).toFloat(), (me.offset.y - over.offset.y).toFloat())
                                                    }
                                                }
                                            },
                                            onDragEnd = { WidgetBoardItems.set(order); dragId = null; dragOffset = Offset.Zero },
                                            onDragCancel = { WidgetBoardItems.set(order); dragId = null; dragOffset = Offset.Zero }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.material3.Icon(
                                    androidx.compose.material.icons.Icons.Filled.DragHandle, contentDescription = "Drag to move",
                                    tint = if (dragging) onAccentColor() else Color.White, modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
            val more = WidgetBoardItems.BUILTINS.filter { it.first !in items }.take(if (maxWidth < 420.dp) 2 else 3)
            if (!editing && spare >= 72.dp && more.isNotEmpty()) Row(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(minOf(spare, 104.dp)),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                more.forEach { (id, label) ->
                    val add = { editing = true; WidgetBoardItems.add(id); selected = id }
                    WidgetPlace(label, widgetIcon(id), Modifier.weight(1f).fillMaxHeight().padTarget("wb-place-$id") { add() }) { add() }
                }
            }
            }
        }
    }
}

/** 922: how high a board of widgets [sizes] is with [cols] beside each other (an Expanded one takes the whole row). Pure. */
internal fun widgetBoardHeight(sizes: List<WidgetSize>, cols: Int): Int {
    var total = 0
    var inRow = 0
    var high = 0
    fun close() { if (inRow > 0) { total += high + 10; inRow = 0; high = 0 } }
    sizes.forEach { s ->
        if (s == WidgetSize.EXPANDED) { close(); total += s.heightDp + 10 } else {
            high = maxOf(high, s.heightDp)
            if (++inRow >= cols) close()
        }
    }
    close()
    return (total - 10).coerceAtLeast(0)
}

internal fun widgetIcon(id: String): androidx.compose.ui.graphics.vector.ImageVector = when (id) {
    WidgetBoardItems.NOW_PLAYING -> androidx.compose.material.icons.Icons.Filled.MusicNote
    WidgetBoardItems.SYSTEM_STATS -> androidx.compose.material.icons.Icons.Filled.Speed
    WidgetBoardItems.SCREEN_MIRROR -> androidx.compose.material.icons.Icons.Filled.Cast
    WidgetBoardItems.VOLUME_MIXER -> androidx.compose.material.icons.Icons.Filled.Tune
    WidgetBoardItems.SOUND_SCREENS -> androidx.compose.material.icons.Icons.Filled.VolumeUp
    WidgetBoardItems.CALENDAR -> androidx.compose.material.icons.Icons.Filled.CalendarMonth
    else -> androidx.compose.material.icons.Icons.Filled.Widgets
}

/** 922: an empty place on the board: one press puts that widget there (the editor opens with it, so it can be sized or taken off at once). */
@Composable
private fun WidgetPlace(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    val line = ShelfTheme.colors.textPrimary.copy(alpha = 0.26f)
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(ShelfTheme.colors.surface.copy(alpha = 0.35f))
            .drawBehind {
                drawRoundRect(
                    line, cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx()),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 6.dp.toPx())))
                )
            }
            .clickable { onClick() }.padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        androidx.compose.material3.Icon(icon, null, tint = ShelfTheme.accent, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(5.dp))
        FullText("Add $label", color = ShelfTheme.colors.textPrimary.copy(alpha = 0.86f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, reserve = false, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

/**
 * Update 299: the picked widget's tools, above the board — move it before / after, its size (cycles through the sizes
 * it allows), back to its default size, remove. Round 40 dp keys: easy to hit on the small lower screen, and each a
 * controller stop with the shared focus ring.
 */
@Composable
private fun WidgetEditBar(
    id: String, index: Int, count: Int, size: WidgetSize, allowed: List<WidgetSize>, modifier: Modifier,
    onMove: (Int) -> Unit, onSize: (WidgetSize) -> Unit, onReset: () -> Unit, onRemove: () -> Unit
) {
    Row(
        modifier.padding(6.dp).clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.72f)).padding(horizontal = 4.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        if (index > 0) EditKey(androidx.compose.material.icons.Icons.Filled.ChevronLeft, "Move earlier", "wb-left") { onMove(-1) }
        if (index < count - 1) EditKey(androidx.compose.material.icons.Icons.Filled.ChevronRight, "Move later", "wb-right") { onMove(1) }
        if (allowed.size > 1) {
            Box(
                Modifier.height(40.dp).clip(RoundedCornerShape(50)).background(ShelfTheme.accent.copy(alpha = 0.85f))
                    .shelfClickable(RoundedCornerShape(50)) { onSize(size.next(allowed)) }
                    .padTarget("wb-size") { onSize(size.next(allowed)) }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) { Text(size.label, color = onAccentColor(), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1) }
        }
        if (size != WidgetSize.NORMAL) EditKey(androidx.compose.material.icons.Icons.Filled.Refresh, "Reset size", "wb-reset", onClick = onReset)
        EditKey(androidx.compose.material.icons.Icons.Filled.Close, "Remove", "wb-remove", danger = true, onClick = onRemove)
    }
}

@Composable
private fun EditKey(icon: androidx.compose.ui.graphics.vector.ImageVector, desc: String, padId: String, danger: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(CircleShape)
            .background(if (danger) com.shelf.launcher.ui.theme.Ds.danger.copy(alpha = 0.30f) else ShelfTheme.colors.textPrimary.copy(alpha = 0.12f))
            .shelfClickable(CircleShape) { onClick() }
            .padTarget(padId) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Icon(icon, contentDescription = desc, tint = if (danger) com.shelf.launcher.ui.theme.Ds.danger else ShelfTheme.colors.textPrimary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun NowPlayingWidget(nowPlaying: NowPlaying?, onPlayPause: () -> Unit, onNext: () -> Unit, onPrevious: () -> Unit, size: WidgetSize = WidgetSize.NORMAL) {
    // (Update 299: its cover follows the widget's size.)
    // (882: on a narrow board - a second screen with its page arrows - the third key was squeezed to a sliver: the cover gives way, the keys stay whole.)
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
    val artSize = widgetArtSize(maxWidth.value, size).dp
    Row(Modifier.fillMaxSize().padding(if (size == WidgetSize.COMPACT) 10.dp else 12.dp), verticalAlignment = Alignment.CenterVertically) {
        val art = nowPlaying?.art
        Box((if (size == WidgetSize.EXPANDED) Modifier.fillMaxHeight().aspectRatio(1f, matchHeightConstraintsFirst = true) else Modifier.size(artSize)).clip(RoundedCornerShape(10.dp)).background(inkTint(0.08f))) {
            if (art != null) androidx.compose.foundation.Image(
                bitmap = art.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
            ) else androidx.compose.material3.Icon( // (838: never an empty square)
                androidx.compose.material.icons.Icons.Filled.MusicNote, contentDescription = null, tint = panelInk().copy(alpha = 0.55f),
                modifier = Modifier.align(Alignment.Center).fillMaxSize(0.4f)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("NOW PLAYING", color = ShelfTheme.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            // (882: the room stays, title and artist together in it - a one-line title stood a blank line away from its artist.)
            Column(
                Modifier.fillMaxWidth().heightIn(min = reservedLinesHeight(15.sp, fontWeight = FontWeight.Bold, lines = 2) +
                    if (size != WidgetSize.COMPACT && nowPlaying?.artist != null) reservedLinesHeight(12.sp) else 0.dp),
                verticalArrangement = Arrangement.Center
            ) {
                FullText(
                    nowPlaying?.title ?: "Nothing playing", color = ShelfTheme.colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 2, reserve = false
                )
                if (size != WidgetSize.COMPACT) nowPlaying?.artist?.let { FullText(it, color = ShelfTheme.textMuted, fontSize = 12.sp, maxLines = 1, reserve = false) }
            }
            Spacer(Modifier.height(if (size == WidgetSize.COMPACT) 4.dp else 8.dp))
            val playing = nowPlaying?.isPlaying == true
            androidx.compose.foundation.layout.BoxWithConstraints {
                // (837, D659: on a small screen with large text the last of the three keys was a sliver - round keys there.)
                val words = maxWidth >= 210.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (words) {
                        EditKey(androidx.compose.material.icons.Icons.Filled.SkipPrevious, "Previous", "wb-np-prev", onClick = onPrevious) // (917: two small typed arrows before)
                        Chip(if (playing) "Pause" else "Play", modifier = Modifier.padTarget("wb-np-play", onPress = onPlayPause), onClick = onPlayPause)
                        EditKey(androidx.compose.material.icons.Icons.Filled.SkipNext, "Next", "wb-np-next", onClick = onNext)
                    } else {
                        EditKey(androidx.compose.material.icons.Icons.Filled.SkipPrevious, "Previous", "wb-np-prev", onClick = onPrevious)
                        EditKey(if (playing) androidx.compose.material.icons.Icons.Filled.Pause else androidx.compose.material.icons.Icons.Filled.PlayArrow, if (playing) "Pause" else "Play", "wb-np-play", onClick = onPlayPause)
                        EditKey(androidx.compose.material.icons.Icons.Filled.SkipNext, "Next", "wb-np-next", onClick = onNext)
                    }
                }
            }
        }
    }
    }
}

/** 882: the Now playing widget's cover in a widget [wDp] wide: what its three round keys (40 dp, 6 apart) and the insets leave. Pure. */
internal fun widgetArtSize(wDp: Float, size: WidgetSize): Float =
    (wDp - (if (size == WidgetSize.COMPACT) 20f else 24f) - 12f - 132f).coerceIn(56f, if (size == WidgetSize.COMPACT) 84f else 110f)

/** Battery, memory, storage and the time, refreshed every couple of seconds while the page is on screen. */
@Composable
private fun SystemStatsWidget(size: WidgetSize = WidgetSize.NORMAL) {
    val context = LocalContext.current
    var battery by remember { mutableStateOf("—") }
    var batteryFraction by remember { mutableStateOf(0f) }
    var memory by remember { mutableStateOf("—") }
    var memoryFraction by remember { mutableStateOf(0f) }
    var storage by remember { mutableStateOf("—") }
    var storageFraction by remember { mutableStateOf(0f) }
    var clock by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            runCatching {
                val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
                val status = i?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                val temp = (i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
                if (level >= 0) {
                    batteryFraction = level.toFloat() / scale
                    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                    battery = "${(batteryFraction * 100).toInt()} %" + (if (charging) " · charging" else "") + (if (temp > 0f) String.format(java.util.Locale.US, " · %.0f °C", temp) else "")
                }
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
                val mi = android.app.ActivityManager.MemoryInfo()
                am.getMemoryInfo(mi)
                val usedMem = mi.totalMem - mi.availMem
                memoryFraction = usedMem.toFloat() / mi.totalMem
                memory = "%.1f of %.1f GB".format(java.util.Locale.US, usedMem / 1e9, mi.totalMem / 1e9)
                val fs = android.os.StatFs(android.os.Environment.getDataDirectory().path)
                val total = fs.blockCountLong * fs.blockSizeLong
                val free = fs.availableBlocksLong * fs.blockSizeLong
                storageFraction = 1f - free.toFloat() / total
                storage = "%.0f GB free of %.0f".format(java.util.Locale.US, free / 1e9, total / 1e9)
                clock = dayClock(java.util.Date())
            }
            kotlinx.coroutines.delay(2_000)
        }
    }
    Column(Modifier.fillMaxSize().padding(if (size == WidgetSize.COMPACT) 10.dp else 14.dp), verticalArrangement = Arrangement.spacedBy(if (size == WidgetSize.EXPANDED) 16.dp else 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("SYSTEM", color = ShelfTheme.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f))
            Text(clock, color = ShelfTheme.colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        StatBar("Battery", battery, batteryFraction, androidx.compose.material.icons.Icons.Filled.BatteryFull)
        // (Update 299: compact shows the battery and the time only.)
        if (size != WidgetSize.COMPACT) {
            StatBar("Memory", memory, memoryFraction, androidx.compose.material.icons.Icons.Filled.Memory)
            StatBar("Storage", storage, storageFraction, androidx.compose.material.icons.Icons.Filled.Storage)
        }
    }
}

@Composable
private fun StatBar(label: String, value: String, fraction: Float, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Icon(icon, null, tint = ShelfTheme.accent, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, color = ShelfTheme.textMuted, fontSize = 11.sp)
            Spacer(Modifier.weight(1f))
            Text(value, color = ShelfTheme.colors.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(3.dp))
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(ShelfTheme.colors.textPrimary.copy(alpha = 0.12f))) {
            Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxSize().clip(RoundedCornerShape(50)).background(ShelfTheme.accent))
        }
    }
}

/**
 * 934 (D1001): whether an app has drawn anything into its widget yet: a word, a picture or a view of its own, with a size. A clock added on the
 * Thor stayed an empty card until Edit gave it another size (once in two tries; why its first picture got lost isn't known).
 */
internal fun widgetShows(v: android.view.View): Boolean = v.visibility == android.view.View.VISIBLE && v.width > 0 && v.height > 0 && when (v) {
    is android.view.ViewGroup -> (0 until v.childCount).any { widgetShows(v.getChildAt(it)) }
    is android.widget.TextView -> !v.text.isNullOrBlank()
    is android.widget.ImageView -> v.drawable != null
    else -> true
}

/** 934: how long after each other an empty widget is asked for again. */
private val WIDGET_AGAIN_MS = longArrayOf(1_500, 4_000, 10_000)

/** Another app's widget, drawn by Android's own host view. */
@Composable
internal fun AppWidgetView(id: Int) {
    val context = LocalContext.current
    val info = remember(id) { runCatching { AppWidgets.manager(context).getAppWidgetInfo(id) }.getOrNull() }
    if (info == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("This widget isn't available any more.", color = ShelfTheme.textMuted, fontSize = 12.sp)
        }
    } else {
        // The laid-out size (update 91: the view's own width / height were still 0 when update ran, so the
        // widget was always told its minimum size and never the real one).
        var sizePx by remember(id) { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
        // (934, D1001: still empty after a moment: a new view, which takes the widget's newest picture, and a size told again)
        var again by remember(id) { mutableStateOf(0) }
        var hosted by remember(id) { mutableStateOf<android.view.View?>(null) }
        LaunchedEffect(id) {
            for (wait in WIDGET_AGAIN_MS) { kotlinx.coroutines.delay(wait); if (hosted?.let { widgetShows(it) } != false) break; again++ }
        }
        androidx.compose.runtime.key(again) { AndroidView(
            factory = { ctx -> AppWidgets.host(ctx).createView(ctx, id, info).also { hosted = it } },
            update = { view ->
                if (sizePx.width > 0 && sizePx.height > 0) {
                    val dm = view.resources.displayMetrics
                    // Update 144: the widget's minimum is in pixels, so it is turned into dp too before comparing.
                    val w = (sizePx.width / dm.density).toInt().coerceAtLeast((info.minWidth / dm.density).toInt())
                    val h = (sizePx.height / dm.density).toInt().coerceAtLeast((info.minHeight / dm.density).toInt())
                    // (Android only passes a size on that differs from the last one)
                    runCatching { view.updateAppWidgetSize(null, w, h - again % 2, w, h) }
                }
            },
            modifier = Modifier.fillMaxSize().onSizeChanged { sizePx = it }
        ) }
    }
}

/**
 * Update 299: the Volume Mixer as a widget — the same mixer as MixerActivity, not a second one: the media volume is
 * Android's own (StreamRow, which follows the volume keys through SystemSync), each app's is AppMixer's (read with
 * AppMixer.apps, set with AppMixer.setVolume, numbered with its tickets), and both re-read when either side changes
 * something (AppMixer.changes). Compact: the media volume; normal: and the app playing; expanded: up to six apps.
 * The ⤢ key opens the full mixer.
 */
@Composable
private fun VolumeMixerWidget(size: WidgetSize) {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    LaunchedEffect(Unit) { com.shelf.launcher.device.SystemSync.start(context) }
    val sync by com.shelf.launcher.device.SystemSync.version.collectAsState()
    val changes by com.shelf.launcher.device.audio.AppMixer.changes.collectAsState()
    val perApp = remember { com.shelf.launcher.device.audio.AppMixer.available(context) }
    val showApps = size != WidgetSize.COMPACT && perApp
    var apps by remember { mutableStateOf<List<com.shelf.launcher.device.audio.AppMixer.AudioApp>?>(null) }
    // Volumes just moved here, shown over what a look in the background reads until they're saved (as the full mixer).
    val held = remember { androidx.compose.runtime.mutableStateMapOf<String, Pair<Int, Long>>() }
    val beforeMute = remember { HashMap<String, Int>() }
    val pending = remember { HashMap<String, kotlinx.coroutines.Job>() }
    suspend fun load() {
        if (!showApps) return
        apps = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { com.shelf.launcher.device.audio.AppMixer.apps(context) }.getOrNull()
        } ?: apps
    }
    LaunchedEffect(showApps, changes) { load() }
    // (A slow second look while it's on screen, as the full mixer: a game that starts making sound shows up.)
    LaunchedEffect(showApps) { while (showApps) { kotlinx.coroutines.delay(6_000L); load() } }
    fun volumeOf(a: com.shelf.launcher.device.audio.AppMixer.AudioApp): Int =
        held[a.packageName]?.takeIf { it.second > android.os.SystemClock.uptimeMillis() }?.first ?: a.volume
    fun commit(a: com.shelf.launcher.device.audio.AppMixer.AudioApp, v: Int) {
        held[a.packageName] = v to (android.os.SystemClock.uptimeMillis() + 3_000L)
        val ticket = com.shelf.launcher.device.audio.AppMixer.ticket(a.packageName)
        pending.remove(a.packageName)?.cancel()
        pending[a.packageName] = scope.launch {
            kotlinx.coroutines.delay(280)
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching { com.shelf.launcher.device.audio.AppMixer.setVolume(context, a.packageName, v, forGame = a.gameOnly, ticket = ticket) }
            }
        }
    }
    fun openMixer() {
        val i = com.shelf.launcher.device.audio.AppMixer.openIntent(context)
        // (On the main screen: an activity started on the second screen's own display opens under the second screen's
        // window and can't be seen — checked on the Thor.)
        val opened = if (android.os.Build.VERSION.SDK_INT >= 26) runCatching {
            context.startActivity(i, android.app.ActivityOptions.makeBasic().setLaunchDisplayId(android.view.Display.DEFAULT_DISPLAY).toBundle())
        }.isSuccess else false
        if (!opened) runCatching { context.startActivity(i) }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = if (size == WidgetSize.COMPACT) 6.dp else 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("VOLUME", color = ShelfTheme.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(ShelfTheme.colors.textPrimary.copy(alpha = 0.08f)).shelfClickable(CircleShape) { openMixer() }.padTarget("wb-mix-open") { openMixer() },
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.OpenInFull, contentDescription = "Open the volume mixer", tint = ShelfTheme.colors.textPrimary, modifier = Modifier.size(18.dp))
            }
        }
        StreamRow("Media", android.media.AudioManager.STREAM_MUSIC, sync, padId = "wb-mix-media")
        if (size != WidgetSize.COMPACT) {
            if (!perApp) Text("Volume per app isn't available on this device — open the mixer for why.", color = ShelfTheme.textMuted, fontSize = 11.sp, lineHeight = 14.sp)
            else {
                val list = apps
                // Playing first, then the ones set to their own volume.
                val shown = list.orEmpty().sortedWith(compareByDescending<com.shelf.launcher.device.audio.AppMixer.AudioApp> { it.playing || it.runningGame != null }.thenBy { it.volume == 100 })
                    .take(if (size == WidgetSize.EXPANDED) 6 else 1)
                when {
                    list == null -> Text("Looking for apps playing sound…", color = ShelfTheme.textMuted, fontSize = 11.sp)
                    shown.isEmpty() -> Text("No app is playing sound.", color = ShelfTheme.textMuted, fontSize = 11.sp)
                    else -> Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                        shown.forEach { a ->
                            val v = volumeOf(a)
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                                val icon = rememberAppIcon(a.packageName)
                                if (icon != null) androidx.compose.foundation.Image(icon, null, modifier = Modifier.size(20.dp).clip(RoundedCornerShape(5.dp)))
                                Spacer(Modifier.width(6.dp))
                                FullText(a.label, color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, reserve = false, modifier = Modifier.weight(1f))
                                Text(if (v == 0) "Muted" else "$v %", color = ShelfTheme.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            VolumeBar(
                                percent = v, steps = 20,
                                onChange = { nv -> commit(a, nv) },
                                onToggle = {
                                    if (v == 0) commit(a, beforeMute.remove(a.packageName) ?: 100)
                                    else { beforeMute[a.packageName] = v; commit(a, 0) }
                                },
                                padId = "wb-mix-${a.packageName}"
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Update 348 (Toni: "controlling the sound per screen" on dual-screen handhelds): one volume for the app on each screen —
 * the game on the top screen, the video or music on the bottom one — so either can be turned up or down without the
 * other. The apps are read from the window manager through the handheld's root service (ScreenApps: AYN / Retroid);
 * under Voltcap's own page the app last used on that screen. Each volume is the mixer's own (AppMixer: the same volume
 * the full mixer and the Volume Mixer widget show, "Just for this game" kept for a running game). A look every 3 s while
 * the widget is on screen. Without the root service or per-app volume, it says why.
 */
@Composable
private fun SoundPerScreenWidget(size: WidgetSize) {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val changes by com.shelf.launcher.device.audio.AppMixer.changes.collectAsState()
    val perApp = remember { com.shelf.launcher.device.audio.AppMixer.available(context) }
    val canTell = remember { com.shelf.launcher.device.audio.ScreenApps.available }
    // This widget's own screen (the second screen it's drawn on), and the main one.
    val here = remember(context) {
        runCatching {
            if (android.os.Build.VERSION.SDK_INT >= 30) context.display?.displayId
            else (context.getSystemService(android.content.Context.WINDOW_SERVICE) as android.view.WindowManager).defaultDisplay.displayId
        }.getOrNull() ?: -1
    }
    var screens by remember { mutableStateOf<Map<Int, com.shelf.launcher.device.audio.ScreenApps.OnScreen>?>(null) }
    var volumes by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val held = remember { androidx.compose.runtime.mutableStateMapOf<String, Pair<Int, Long>>() }
    val beforeMute = remember { HashMap<String, Int>() }
    val pending = remember { HashMap<String, kotlinx.coroutines.Job>() }
    suspend fun look() {
        val own = context.packageName
        val got = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { com.shelf.launcher.device.audio.ScreenApps.read(own) }.getOrNull() to
                runCatching { com.shelf.launcher.device.audio.AppMixer.effective(context) }.getOrDefault(emptyMap())
        }
        got.first?.let { screens = it }
        volumes = got.second
    }
    LaunchedEffect(changes) { if (canTell && perApp) look() }
    LaunchedEffect(Unit) { while (canTell && perApp) { kotlinx.coroutines.delay(3_000L); look() } }
    fun volumeOf(pkg: String): Int = held[pkg]?.takeIf { it.second > android.os.SystemClock.uptimeMillis() }?.first ?: (volumes[pkg] ?: 100)
    fun commit(pkg: String, v: Int) {
        held[pkg] = v to (android.os.SystemClock.uptimeMillis() + 3_000L)
        val ticket = com.shelf.launcher.device.audio.AppMixer.ticket(pkg)
        pending.remove(pkg)?.cancel()
        pending[pkg] = scope.launch {
            kotlinx.coroutines.delay(280)
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    // (The running game's own volume where it has one — "Just for this game" — else the app's.)
                    val g = com.shelf.launcher.device.audio.AppMixer.runningGame(context)
                    val forGame = g != null && g.packageName == pkg && com.shelf.launcher.device.audio.AppMixer.gameVolume(context, g.key) != null
                    com.shelf.launcher.device.audio.AppMixer.setVolume(context, pkg, v, forGame = forGame, ticket = ticket)
                }
            }
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = if (size == WidgetSize.COMPACT) 6.dp else 10.dp)) {
        Text("SOUND PER SCREEN", color = ShelfTheme.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(4.dp))
        when {
            !perApp -> Text("Volume per app isn't available on this device — the Volume Mixer says why.", color = ShelfTheme.textMuted, fontSize = 11.sp, lineHeight = 14.sp)
            !canTell -> Text("This handheld doesn't let Voltcap see which app each screen shows (it needs the handheld's own root service, as on AYN and Retroid).", color = ShelfTheme.textMuted, fontSize = 11.sp, lineHeight = 14.sp)
            screens == null -> Text("Looking at the screens…", color = ShelfTheme.textMuted, fontSize = 11.sp)
            else -> Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                val main = android.view.Display.DEFAULT_DISPLAY
                // The main screen first, then this one (and any other).
                val order = listOf(main, here) + screens.orEmpty().keys.filter { it != main && it != here }
                order.distinct().forEach { d ->
                    val name = when (d) { main -> "Main screen"; here -> "This screen"; else -> "Screen $d" }
                    val on = screens.orEmpty()[d]
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        Text(name.uppercase(), color = ShelfTheme.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                        if (on != null && !on.showing) Text("  · last used", color = ShelfTheme.textMuted, fontSize = 9.sp)
                    }
                    if (on == null) Text("Nothing but Voltcap here.", color = ShelfTheme.textMuted, fontSize = 11.sp)
                    else {
                        val pkg = on.packageName
                        val v = volumeOf(pkg)
                        val label = remember(pkg) {
                            runCatching { context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                            val icon = rememberOwnAppIcon(pkg)
                            if (icon != null) androidx.compose.foundation.Image(icon, null, modifier = Modifier.size(20.dp).clip(RoundedCornerShape(5.dp)))
                            Spacer(Modifier.width(6.dp))
                            FullText(label, color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, reserve = false, modifier = Modifier.weight(1f))
                            Text(if (v == 0) "Muted" else "$v %", color = ShelfTheme.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        VolumeBar(
                            percent = v, steps = 20,
                            onChange = { nv -> commit(pkg, nv) },
                            onToggle = {
                                if (v == 0) commit(pkg, beforeMute.remove(pkg) ?: 100)
                                else { beforeMute[pkg] = v; commit(pkg, 0) }
                            },
                            padId = "wb-screen-$d"
                        )
                    }
                }
            }
        }
    }
}
