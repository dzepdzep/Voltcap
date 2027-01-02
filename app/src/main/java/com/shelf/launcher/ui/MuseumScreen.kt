package com.shelf.launcher.ui

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.shelf.launcher.data.ConsoleNames
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.museum.Camera
import com.shelf.launcher.museum.Exhibit
import com.shelf.launcher.museum.Handheld
import com.shelf.launcher.museum.HandheldColour
import com.shelf.launcher.museum.HandheldStand
import com.shelf.launcher.museum.Handhelds
import com.shelf.launcher.museum.MuseumAct
import com.shelf.launcher.museum.MuseumContent
import com.shelf.launcher.museum.MuseumLoader
import com.shelf.launcher.museum.MuseumNews
import com.shelf.launcher.museum.MuseumPack
import com.shelf.launcher.museum.MuseumPad
import com.shelf.launcher.museum.MuseumPlan
import com.shelf.launcher.museum.MuseumRenderer
import com.shelf.launcher.museum.MuseumStyle
import com.shelf.launcher.museum.MuseumSurface
import com.shelf.launcher.museum.MuseumWalk
import com.shelf.launcher.museum.PictureFrom
import com.shelf.launcher.museum.RoomKind
import com.shelf.launcher.museum.RoomPack
import com.shelf.launcher.museum.Slot
import com.shelf.launcher.ui.theme.Ds
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlin.math.hypot

/** 911: what the app gives the museum: the exhibits and what is known about each, and where its buttons lead. */
internal class MuseumShow(
    val exhibits: List<Exhibit>,
    /** What the empty hall says ([MuseumContent.nothing]). */
    val nothing: Pair<String, List<String>>,
    val picture: (Exhibit) -> PictureFrom?,
    /** "Played" to "12 h 5 min" and so on: only what is really known. */
    val facts: (Exhibit) -> List<Pair<String, String>>,
    val onAchievements: (Exhibit) -> Unit,
    val onLook: (Game) -> Unit,
    val onPlay: (Game) -> Unit,
    /** 955: a console's games on the home screen (its platform). */
    val onConsole: (String) -> Unit = {}
) {
    /** "3 games mastered · 8 most played · 12 consoles": only what there is. */
    val sum: String get() = RoomKind.values().mapNotNull { k ->
        val n = exhibits.count { it.kind == k }
        if (n == 0) null else when (k) {
            RoomKind.ENTRANCE -> null
            RoomKind.MASTERY -> MuseumPack.mastered(n)
            RoomKind.PLAYED -> "$n most played"
            RoomKind.FINISHED -> "$n finished"
            RoomKind.CONSOLES -> if (n == 1) "1 console" else "$n consoles"
        }
    }.joinToString(" · ").ifEmpty { nothing.first }
}

private val RoomKind.sign: ImageVector get() = when (this) {
    RoomKind.ENTRANCE -> Icons.Filled.MeetingRoom
    RoomKind.MASTERY -> Icons.Filled.EmojiEvents
    RoomKind.PLAYED -> Icons.Filled.HourglassBottom
    RoomKind.FINISHED -> Icons.Filled.Star
    RoomKind.CONSOLES -> Icons.Filled.SportsEsports
}

/** What it is, over its page's facts. */
private val Exhibit.where: String get() = if (kind == RoomKind.CONSOLES) "Your consoles" else if (steam) "Steam" else ConsoleNames.label(console)

/** Something in place of the drawn rooms: it moves the walk and says where you are. */
internal typealias MuseumStageFor = @Composable (MuseumWalk, (Int, Slot?, Boolean) -> Unit) -> Unit

/** What lies over the museum. */
internal sealed interface MuseumSheet {
    class Card(val exhibit: Exhibit, /** opened from the list: B goes back there */ val fromList: Boolean) : MuseumSheet
    /** [tab]: 0 rooms, 1 exhibits, 2 how it looks. */
    data class Guide(val tab: Int) : MuseumSheet
    /** 958: at the table with your handheld. */
    data object Yours : MuseumSheet
    /** 958: Start: the small menu. */
    data object Menu : MuseumSheet
}

/** Where you were, for coming back after a game (half an hour, then you come in by the door again). */
internal object MuseumPlace {
    var walk: MuseumWalk? = null
    var leftAt = 0L
}

/**
 * 911: the museum's page: the rooms fill the screen, you walk with the left stick and look with the right one, A looks closer at an exhibit.
 * The guide (X) has every room and every exhibit as plain rows too, so nothing needs the walking.
 */
@Composable
internal fun MuseumScreen(
    show: MuseumShow, onDismiss: () -> Unit,
    /** Tests: what stands in for the drawn rooms, and what is open. */
    stage: MuseumStageFor? = null, startSheet: MuseumSheet? = null
) {
    ScaledDialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false, dismissOnClickOutside = false)) {
        ImmersiveDialogWindow()
        MuseumPage(show, onDismiss, stage, startSheet)
    }
}

@Composable
internal fun MuseumPage(show: MuseumShow, onDismiss: () -> Unit, stage: MuseumStageFor?, startSheet: MuseumSheet?) {
    com.shelf.launcher.Breadcrumbs.mark("MuseumPage")
    val sounds = LocalUiSounds.current
    val plan = remember(show.exhibits.map { Triple(it.key, it.at, it.amount) }, Features.museumHeld.state.value) { MuseumPlan.of(show.exhibits, Handheld.mine(Features.museumHeld.value, Handhelds.device)) }
    val walk = remember {
        val old = MuseumPlace.walk?.takeIf { android.os.SystemClock.elapsedRealtime() - MuseumPlace.leftAt < 30 * 60_000L }
        (old ?: MuseumWalk(plan)).also { MuseumPlace.walk = it }
    }
    remember(plan) { walk.take(plan); plan }
    val pad = remember(walk) { MuseumPad(walk) }
    var broken by remember { mutableStateOf(false) }
    val asList = broken || Features.museumList.state.value
    // (917, D959: the buttons keep the first back() / act() they were given - whatever these ask is read when they run, not when they were made.)
    val listNow = { broken || Features.museumList.state.value }
    val planNow by rememberUpdatedState(plan)
    val leave by rememberUpdatedState(onDismiss)
    var room by remember { mutableIntStateOf(plan.roomAt(walk.x, walk.z)?.id ?: 0) }
    var facing by remember { mutableStateOf<Slot?>(null) }
    var close by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf(startSheet) }
    var hints by remember { mutableStateOf(true) }
    val wake = remember { arrayOf({}) }
    // 958 (owner: "only the user owned console should be there"): your own handheld in the middle.
    val stand = remember { HandheldStand() }
    var taken by remember { mutableStateOf(false) }
    stand.open = sheet is MuseumSheet.Yours
    walk.lowTo = if (sheet is MuseumSheet.Yours) 1f else 0f
    val volt = Features.museumVolt.state.value
    walk.third = volt && Features.museumThird.state.value && sheet !is MuseumSheet.Yours
    LaunchedEffect(walk.third) { wake[0]() }

    fun open(s: MuseumSheet?) { if (s != null && sheet == null) sounds?.play(UiSound.OPEN); pad.release(); sheet = s }
    fun near(e: Exhibit, at: Boolean) { planNow.slots.firstOrNull { it.exhibit.key == e.key }?.let { walk.goTo(it, at); wake[0]() } }
    fun back() {
        sounds?.play(UiSound.BACK)
        val s = sheet
        when {
            taken -> {}
            s is MuseumSheet.Card && (s.fromList || listNow()) -> sheet = MuseumSheet.Guide(1)
            s is MuseumSheet.Menu -> open(null)
            listNow() || s == null -> leave()
            else -> open(null)
        }
    }
    fun toTable() { planNow.table?.let { walk.goTo(it); open(MuseumSheet.Yours); wake[0]() } }
    fun paint(c: HandheldColour) { val h = planNow.held ?: return; val kept = Features.museumColours.value; if (!taken && c != Handheld.colour(h, kept)) { sounds?.play(UiSound.MOVE); Features.museumColours.value = Handheld.keep(h, c, kept) } }
    fun nextColour(step: Int) { val h = planNow.held ?: return; h.colours.getOrNull(h.colours.indexOf(Handheld.colour(h, Features.museumColours.value)) + step)?.let { paint(it) } }
    fun pickUp() {
        if (taken) return
        sounds?.play(UiSound.SELECT); taken = true; stand.taken = true; wake[0]()
    }
    fun act(a: MuseumAct) {
        when (a) {
            MuseumAct.MENU -> open(MuseumSheet.Menu)
            MuseumAct.LOOK -> if (facing != null && facing === planNow.table) toTable() else facing?.let { near(it.exhibit, false); open(MuseumSheet.Card(it.exhibit, false)) }
            MuseumAct.BEFORE, MuseumAct.NEXT -> walk.neighbour(if (a == MuseumAct.NEXT) 1 else -1)?.let { sounds?.play(UiSound.MOVE); walk.goTo(it) }
            MuseumAct.MAP -> open(MuseumSheet.Guide(0))
            MuseumAct.VIEW -> if (Features.museumVolt.state.value) Features.museumThird.toggle()
            MuseumAct.LEAVE -> back()
        }
        wake[0]()
    }
    LaunchedEffect(Unit) { sounds?.play(UiSound.OPEN) }
    if (TestHooks.museum.intValue > 0) LaunchedEffect(sheet) {
        android.util.Log.e("VoltcapQA", "museum sheet=" + when (val s = sheet) { is MuseumSheet.Card -> "card"; is MuseumSheet.Guide -> "guide${s.tab}"; MuseumSheet.Yours -> "handheld"; MuseumSheet.Menu -> "menu"; null -> "none" } + " exhibits=${show.exhibits.size} list=$asList")
    }
    // The first lines about the buttons go once you have found your way.
    LaunchedEffect(Unit) { snapshotFlow { room to facing }.collect { if (room > 0 && facing != null) { kotlinx.coroutines.delay(9_000); hints = false } } }
    DisposableEffect(Unit) { onDispose { pad.release(); walk.asideTo = 0f; MuseumPlace.leftAt = android.os.SystemClock.elapsedRealtime(); walk.lowTo = 0f } }
    // (Should the drawing not answer: you are back all the same.)
    if (taken) LaunchedEffect(Unit) { kotlinx.coroutines.delay((HandheldStand.TAKE * 1000).toLong() + 900L); walk.enter(); leave() }
    MuseumInput(walking = sheet == null && !asList, pad = pad, wake = { wake[0]() }, onBack = { back() }, onAct = { act(it) }, onMenu = { if (sheet is MuseumSheet.Menu) back() else if (!taken) open(MuseumSheet.Menu) }, onTab = { step ->
        if (sheet is MuseumSheet.Yours) nextColour(step)
        val g = sheet ?: if (asList) MuseumSheet.Guide(1) else null
        if (g is MuseumSheet.Guide) sheet = MuseumSheet.Guide(if (asList) (if (g.tab == 2) 1 else 2) else (g.tab + step).mod(3))
    })

    val fog = Features.museumStyle.state.value.fog.let { Color(it.r, it.g, it.b) }
    BoxWithConstraints(Modifier.fillMaxSize().background(if (asList) ShelfTheme.colors.surface else fog).noteInput()) {
        val narrow = maxWidth < 700.dp
        val share = if (asList) 1f else if (narrow) 0.60f else 0.46f
        if (!asList) {
            walk.asideTo = if (sheet is MuseumSheet.Card) share * 0.92f else 0f
            LaunchedEffect(sheet) { wake[0]() }
            val at = { r: Int, s: Slot?, n: Boolean -> room = r; facing = s; close = n }
            if (stage != null) stage(walk, at) else OnceWindowShows { MuseumStage(show, plan, walk, wake, at, { broken = true }, stand) { walk.enter(); leave() } }
            if (sheet == null) {
                MuseumTouch(walk, pad, { wake[0]() }) { u, v, aspect ->
                    val r = plan.roomAt(walk.x, walk.z)
                    if (r?.id == 0 && plan.table != null && Camera.of(walk, aspect).table(u, v)) { toTable(); return@MuseumTouch }
                    val s = r?.let { Camera.of(walk, aspect).pick(it, u, v) }
                    if (s != null) { if (s === facing) act(MuseumAct.LOOK) else { walk.goTo(s); wake[0]() } }
                    // (917: a tap on the floor walks there.)
                    else Camera.of(walk, aspect).floor(u, v)?.let { (fx, fz) -> if (walk.goToFloor(fx, fz)) wake[0]() }
                }
                MuseumHud(plan, room, facing, close, hints, volt, ::act)
            }
            if (sheet is MuseumSheet.Yours) {
                plan.held?.let { h -> HandheldTable(
                    h, Handheld.colour(h, Features.museumColours.state.value), taken, onStep = ::nextColour, onColour = ::paint, onTake = ::pickUp, onBack = ::back,
                    onTap = { u, v, aspect -> if (stand.model?.let { HandheldStand.under(Camera.of(walk, aspect), it, u, v) } == true) pickUp() }
                ) }
            }
        }
        val s = (sheet ?: if (asList) MuseumSheet.Guide(1) else null).let { if (it is MuseumSheet.Menu && asList) MuseumSheet.Guide(1) else it }
        if (s is MuseumSheet.Card || s is MuseumSheet.Guide) Box(
            Modifier.align(Alignment.CenterEnd).fillMaxHeight().then(if (asList) Modifier.fillMaxWidth() else Modifier.width((maxWidth * share).coerceAtMost(520.dp)))
                .background(ShelfTheme.colors.surface)
        ) {
            when (s) {
                is MuseumSheet.Card -> key(s.exhibit.key) { MuseumCard(show, s.exhibit, ::back) }
                is MuseumSheet.Guide -> MuseumGuide(
                    show, plan, room, s.tab, asList, onTab = { sheet = MuseumSheet.Guide(it) },
                    onRoom = { walk.jump(it); open(null); wake[0]() },
                    onExhibit = { near(it, true); sheet = MuseumSheet.Card(it, true) }, onBack = ::back
                )
                else -> {}
            }
        }
        if (sheet is MuseumSheet.Menu) MuseumMenu(!asList, plan.held, onLeave = { leave() }, onHandheld = { toTable() }, onMap = { sheet = if (asList) null else MuseumSheet.Guide(0) }, onLook = { sheet = MuseumSheet.Guide(2) }, onBack = ::back)
    }
}

/** (Its own class: inside an object made on the spot, a call to the page's own `at` would have called itself for ever.) */
internal class MuseumTold(private val onAt: (Int, Slot?, Boolean) -> Unit, private val onReady: () -> Unit, private val onLost: () -> Unit, private val onBroken: (String) -> Unit, private val onPicked: () -> Unit = {}) : MuseumNews {
    override fun picked() = onPicked()
    override fun at(room: Int, facing: Slot?, near: Boolean) = onAt(room, facing, near)
    override fun ready() = onReady()
    override fun lost() = onLost()
    override fun broken(why: String) = onBroken(why)
}

/**
 * 917 (D956, AYN Thor, Android 13): shows [content] once the page's window is really on the screen. A window that opens with the 3D rooms
 * already in it waits for their first picture before it shows, that picture waited for the window, and the app stopped answering. With the
 * rooms put into a window that is there already, they came at once. (After a second and a half they come in any case.)
 */
@Composable
internal fun OnceWindowShows(content: @Composable () -> Unit) {
    val window = LocalWindowInfo.current
    var up by remember { mutableStateOf(false) }
    LaunchedEffect(window) {
        kotlinx.coroutines.withTimeoutOrNull(1_500) { snapshotFlow { window.isWindowFocused }.first { it } }
        repeat(2) { androidx.compose.runtime.withFrameNanos { } }
        up = true
    }
    if (up) content()
}

/** 917 (D958): Automatic starts with everything where the chip is quick and the handheld has memory; it lowers itself when pictures come too slowly. */
internal fun museumFull(context: android.content.Context): Boolean =
    !com.shelf.launcher.device.DevicePerformance.isLowEnd(context) && !com.shelf.launcher.device.MemoryBudget.littleRam(context)

/** The drawn rooms: one surface, made anew when what it is made of changes; asleep while nothing moves or another page is in front. */
@Composable
private fun MuseumStage(show: MuseumShow, plan: MuseumPlan, walk: MuseumWalk, wake: Array<() -> Unit>, onAt: (Int, Slot?, Boolean) -> Unit, onBroken: () -> Unit, stand: HandheldStand, onPicked: () -> Unit) {
    val context = LocalContext.current
    val style = Features.museumStyle.state.value
    val volt = Features.museumVolt.state.value
    val quality = TestHooks.museumQuality.value ?: Features.museumQuality.state.value
    val full = when (quality) {
        Features.MuseumQuality.FULL -> true
        Features.MuseumQuality.LIGHT -> false
        Features.MuseumQuality.AUTO -> remember { museumFull(context) }
    }
    var lost by remember { mutableIntStateOf(0) }
    val at by rememberUpdatedState(onAt)
    val broke by rememberUpdatedState(onBroken)
    val picked by rememberUpdatedState(onPicked)
    key(style, volt, full, quality) {
        var ready by remember { mutableStateOf(false) }
        var here by remember { mutableIntStateOf(plan.roomAt(walk.x, walk.z)?.id ?: 0) }
        val renderer = remember {
            MuseumRenderer(walk, style, full, volt, MuseumTold({ r, s, n -> here = r; at(r, s, n) }, { ready = true }, { lost++ }, { why -> com.shelf.launcher.Breadcrumbs.mark("museum: $why"); broke() }, { picked() }), stand)
        }
        val surface = remember { MuseumSurface(context, renderer, full, quality == Features.MuseumQuality.AUTO) }
        DisposableEffect(surface) { wake[0] = surface::wake; onDispose { wake[0] = {} } }
        val owner = LocalLifecycleOwner.current
        DisposableEffect(owner, surface) {
            val o = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) surface.start() else if (e == Lifecycle.Event.ON_PAUSE) surface.stop() }
            owner.lifecycle.addObserver(o)
            onDispose { owner.lifecycle.removeObserver(o); surface.stop() }
        }
        LaunchedEffect(plan, lost) {
            MuseumLoader(plan, style, full, volt, show.nothing, { e, near -> show.picture(e)?.let { MuseumLoader.load(context, it, near, full) } }, { m ->
                @Suppress("UNCHECKED_CAST")
                when (m) { is RoomPack -> renderer.room(m); is Set<*> -> renderer.drop(m as Set<Int>); is Map<*, *> -> renderer.materials(m as Map<String, android.graphics.Bitmap>) }
                surface.wake()
            }, { e, near -> MuseumCases.standing(context, e, MuseumCases.side(context, e.game, gameDisplayName(e.title), e.game?.platform ?: MuseumCases.platformOf(e.console) ?: e.console, near)) }, com.shelf.launcher.museum.Sculpt.table(context.assets)[com.shelf.launcher.museum.Sculpt.TABLE]).run(snapshotFlow { here })
        }
        // 958: your handheld in the colour you gave it: there while you are in the entrance hall or next door. A new colour comes in one picture, the old one stays until then.
        LaunchedEffect(plan, lost) {
            val h = plan.held ?: run { renderer.handheldAway(); return@LaunchedEffect }
            val home = homePicture(context.findActivity()); home?.let { renderer.home(it); surface.wake() }
            val wide = home?.let { it.width.toFloat() / it.height }; var have: HandheldColour? = null
            snapshotFlow { (here == 0 || 0 in plan.next(here)) to Handheld.colour(h, Features.museumColours.state.value) }.collectLatest { (close, c) ->
                if (!close) { if (have != null) { have = null; renderer.handheldAway() }; return@collectLatest }
                if (have != c) kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { Handhelds.read(c, context.assets, if (full) 2048 else 1024, wide) }?.let { stand.model = it.model; renderer.handheld(it); have = c; surface.wake() }
            }
        }
        if (TestHooks.museum.intValue > 0) LaunchedEffect(renderer) {
            // QA: a line every two seconds; `drawn` must not grow while nothing moves.
            while (true) { android.util.Log.e("VoltcapQA", "museum room=$here drawn=${renderer.drawn} pace=${"%.1f".format(java.util.Locale.US, renderer.pace)} mirror=${renderer.mirror} full=$full ready=$ready x=${walk.x} z=${walk.z}"); kotlinx.coroutines.delay(2_000) }
        }
        AndroidView({ surface }, Modifier.fillMaxSize())
        // The lights go on: dark until the first room is there.
        val dark by animateFloatAsState(if (ready) 0f else 1f, tween(420), label = "museum")
        if (dark > 0f) Box(Modifier.fillMaxSize().background(style.fog.let { Color(it.r, it.g, it.b) }.copy(alpha = dark)), contentAlignment = Alignment.Center) {
            var slow by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { kotlinx.coroutines.delay(700); slow = true }
            if (slow && !ready) FullText("Opening the museum", color = ink(style), fontSize = 14.sp)
        }
    }
}

private fun ink(style: MuseumStyle) = if (style.fog.r > 0.5f) Color(0xFF2B2417) else Color.White

/** The controller, taken where the page's own window gets it. On a card or the guide only B stays here; the rest moves through the buttons. */
@Composable
private fun MuseumInput(walking: Boolean, pad: MuseumPad, wake: () -> Unit, onBack: () -> Unit, onAct: (MuseumAct) -> Unit, onMenu: () -> Unit, onTab: (Int) -> Unit) {
    val view = LocalView.current
    val walks by rememberUpdatedState(walking)
    val back by rememberUpdatedState(onBack)
    val act by rememberUpdatedState(onAct)
    val turn by rememberUpdatedState(onTab)
    val menu by rememberUpdatedState(onMenu)
    val front = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(front) { if (!front) pad.release() }
    DisposableEffect(view, pad) {
        val window = (view.parent as? DialogWindowProvider)?.window
        val original = window?.callback
        if (window == null || original == null) return@DisposableEffect onDispose { }
        val wrapped = object : android.view.Window.Callback by original {
            // A press begun on a card ends there, and the other way round.
            private var began = 0
            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                val down = event.action == KeyEvent.ACTION_DOWN
                if (event.keyCode == KeyEvent.KEYCODE_BUTTON_B || event.keyCode == KeyEvent.KEYCODE_BACK || event.keyCode == KeyEvent.KEYCODE_ESCAPE) {
                    if (down) { if (event.repeatCount == 0) began = event.keyCode } else if (began == event.keyCode && !event.isCanceled) { began = 0; back() }
                    return true
                }
                // (958: Start is the small menu everywhere in the museum, with the way back first.)
                if (event.keyCode == KeyEvent.KEYCODE_BUTTON_START || event.keyCode == KeyEvent.KEYCODE_MENU) { if (down && event.repeatCount == 0) menu(); return true }
                if (walks) {
                    KeyInput.lastWasKey = true
                    val took = pad.key(event.keyCode, down, event.repeatCount == 0) { act(it) }
                    if (took) { wake(); return true }
                } else if (event.keyCode == KeyEvent.KEYCODE_BUTTON_L1 || event.keyCode == KeyEvent.KEYCODE_BUTTON_R1) {
                    if (down && event.repeatCount == 0) turn(if (event.keyCode == KeyEvent.KEYCODE_BUTTON_R1) 1 else -1)
                    return true
                }
                return original.dispatchKeyEvent(event)
            }

            override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
                if (walks && event.isFromSource(InputDevice.SOURCE_JOYSTICK) && event.action == MotionEvent.ACTION_MOVE) {
                    fun a(x: Int) = event.getAxisValue(x)
                    pad.sticks(
                        a(MotionEvent.AXIS_X), a(MotionEvent.AXIS_Y), a(MotionEvent.AXIS_Z), a(MotionEvent.AXIS_RZ), a(MotionEvent.AXIS_HAT_X), a(MotionEvent.AXIS_HAT_Y),
                        maxOf(maxOf(a(MotionEvent.AXIS_LTRIGGER), a(MotionEvent.AXIS_BRAKE)), maxOf(a(MotionEvent.AXIS_RTRIGGER), a(MotionEvent.AXIS_GAS)))
                    )
                    HomeIdle.poke(); wake()
                    return true
                }
                return original.dispatchGenericMotionEvent(event)
            }
        }
        window.callback = wrapped
        onDispose { if (window.callback === wrapped) window.callback = original }
    }
}

/** Fingers: the left third is a stick that starts where you touch, the rest looks around; a tap is a tap on what hangs there. */
@Composable
private fun MuseumTouch(walk: MuseumWalk, pad: MuseumPad, wake: () -> Unit, onTap: (Float, Float, Float) -> Unit) {
    val tap by rememberUpdatedState(onTap)
    Box(Modifier.fillMaxSize().pointerInput(walk, pad) {
        awaitEachGesture {
            val first = awaitFirstDown(requireUnconsumed = true)
            val reach = 64.dp.toPx(); val slop = viewConfiguration.touchSlop
            var stick = if (first.position.x < size.width * 0.36f) first.id else null
            var stickFrom = first.position
            val start = first.position; var far = false
            val t0 = first.uptimeMillis; var t1 = t0
            while (true) {
                val e = awaitPointerEvent()
                e.changes.forEach { c ->
                    if (c.pressed && !c.previousPressed && stick == null && c.position.x < size.width * 0.36f) { stick = c.id; stickFrom = c.position }
                    if (c.id == stick) {
                        if (!c.pressed) { stick = null; pad.finger(0f, 0f) }
                        else { val d = c.position - stickFrom; if (d.getDistance() > slop) far = true; if (far) pad.finger((d.x / reach).coerceIn(-1f, 1f), (d.y / reach).coerceIn(-1f, 1f)) }
                    } else if (c.pressed && c.previousPressed) {
                        val d = c.position - c.previousPosition
                        if (hypot(c.position.x - start.x, c.position.y - start.y) > slop) far = true
                        // (The room follows the finger, as a picture you push.)
                        if (far) walk.drag(-d.x / size.width * 1.9f, d.y / size.height * 1.1f)
                    }
                    t1 = c.uptimeMillis; c.consume()
                }
                wake(); HomeIdle.poke()
                if (e.changes.none { it.pressed }) break
            }
            pad.finger(0f, 0f); wake()
            if (!far && t1 - t0 < 350) tap(start.x / size.width * 2f - 1f, 1f - start.y / size.height * 2f, size.width.toFloat() / size.height)
        }
    })
}

/** What stands over the picture while you walk: the room, what is in front of you, and the buttons as long as they are new to you. */
@Composable
private fun MuseumHud(plan: MuseumPlan, room: Int, facing: Slot?, close: Boolean, hints: Boolean, volt: Boolean, act: (MuseumAct) -> Unit) {
    val back = Color(0xB30B0E16)
    Box(Modifier.fillMaxSize().padding(16.dp)) {
        plan.rooms.getOrNull(room)?.let { r ->
            FullText(
                r.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, reserve = false,
                modifier = Modifier.align(Alignment.TopStart).widthIn(max = 260.dp).clip(uiRounded(50)).background(back).padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }
        // (Only for a finger: with the controller X and B do the same, and the D-pad walks.)
        Row(Modifier.align(Alignment.TopEnd), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (volt) HudButton(Icons.Filled.Visibility, "Look from behind Volt, or through your own eyes", back) { act(MuseumAct.VIEW) }
            HudButton(Icons.Filled.Map, "Map", back) { act(MuseumAct.MAP) }
            HudButton(Icons.Filled.Close, "Leave the museum", back) { act(MuseumAct.LEAVE) }
        }
        // (In the corner, and only its button right before a picture: its plaque says the name and the day, and this stood on it.)
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (facing != null && facing === plan.table) Row(
                Modifier.widthIn(max = 460.dp).clip(uiRounded(18.dp)).background(back).fingerOnly().shelfClickable(uiRounded(18.dp)) { act(MuseumAct.LOOK) }.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlyphPill("A"); Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f, fill = false)) {
                    FullText(plan.held?.full.orEmpty(), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, reserve = false)
                    FullText("Pick it up to go back to Voltcap", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, reserve = false)
                }
            } else facing?.let { s ->
                Row(
                    Modifier.widthIn(max = 460.dp).clip(uiRounded(18.dp)).background(back).fingerOnly()
                        .shelfClickable(uiRounded(18.dp)) { act(MuseumAct.LOOK) }.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlyphPill("A")
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f, fill = false)) {
                        if (close) FullText("Look closer", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, reserve = false, modifier = Modifier.semantics { contentDescription = "Look closer at " + gameDisplayName(s.exhibit.title) })
                        else FullText(gameDisplayName(s.exhibit.title), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 2, reserve = false)
                        if (!close) FullText(if (s.exhibit.kind != RoomKind.MASTERY) "Look closer · " + s.exhibit.line else listOfNotNull("Look closer", MuseumContent.day(s.exhibit.at)?.let { "mastered $it" }).joinToString(" · "), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, reserve = false)
                    }
                }
            }
            // (920: not right before a picture, as its name: it stood on the plaque's last line - AYN Thor, qa-918.)
            if (hints && !close) {
                val keys = listOf("L" to "Walk", "R" to "Look around", "L1 R1" to "Next exhibit", "X" to "Map") + (if (volt) listOf("Y" to "From behind") else emptyList()) + listOf("Start" to "Menu", "B" to "Leave")
                Box(Modifier.align(Alignment.CenterHorizontally).clip(uiRounded(16.dp)).background(back).padding(horizontal = 12.dp, vertical = 6.dp)) { MuseumKeys(keys) }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun MuseumKeys(keys: List<Pair<String, String>>) {
    if (androidx.compose.ui.platform.LocalInputModeManager.current.inputMode != androidx.compose.ui.input.InputMode.Keyboard && !KeyInput.lastWasKey) {
        FullText("Left side of the screen: walk. Right side: look around. Tap a picture or the floor to go there.", color = Color.White, fontSize = 12.sp, maxLines = 3, reserve = false, textAlign = TextAlign.Center)
        return
    }
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        keys.forEach { (k, what) ->
            Row(verticalAlignment = Alignment.CenterVertically) { GlyphPill(k); Spacer(Modifier.width(5.dp)); FullText(what, color = Color.White, fontSize = 11.sp, reserve = false) }
        }
    }
}

/** The controller never rests on it: while you walk it has its own keys, a lit button would only promise that A presses it. */
private fun Modifier.fingerOnly() = focusProperties { canFocus = false }

@Composable
private fun HudButton(icon: ImageVector, label: String, back: Color, onClick: () -> Unit) {
    Box(Modifier.size(40.dp).clip(CircleShape).background(back).fingerOnly().shelfClickable(CircleShape) { onClick() }.semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

/** One exhibit: what is really known about it, and the ways on. The buttons stay at the foot, the words scroll above them. */
@Composable
private fun MuseumCard(show: MuseumShow, e: Exhibit, onBack: () -> Unit) {
    val text = ShelfTheme.colors.textPrimary
    val scroll = rememberScrollState()
    // (Up / Down read on when the words are longer than their room.)
    Column(Modifier.fillMaxSize().dpadScroll(scroll).padding(horizontal = 18.dp, vertical = 14.dp)) {
        Column(Modifier.weight(1f).verticalScroll(scroll)) {
            Row(verticalAlignment = Alignment.Top) {
                ExhibitPicture(show, e, 84)
                Column(Modifier.weight(1f)) {
                    WholeWordsText(gameDisplayName(e.title), color = text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    FullText(e.where, color = ShelfTheme.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, reserve = false)
                }
                Spacer(Modifier.width(8.dp))
                CloseButton(onBack)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().voltSurface(uiRounded(16.dp)).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(e.kind.sign, null, tint = Color(0xFFE0A830), modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    WholeWordsText(if (e.kind != RoomKind.MASTERY) e.line else MuseumContent.day(e.at)?.let { "Mastered on $it" } ?: "Mastered", color = text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    WholeWordsText(if (e.kind == RoomKind.MASTERY) MuseumContent.how(e) else e.small, color = ShelfTheme.textMuted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            show.facts(e).forEach { (what, value) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    WholeWordsText(what, color = ShelfTheme.textMuted, fontSize = 13.sp)
                    Spacer(Modifier.width(12.dp))
                    WholeWordsText(value, color = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                }
            }
            if (e.game == null && e.kind == RoomKind.MASTERY) MutedNote("This game isn't on this handheld: the exhibit comes from your account.")
        }
        Spacer(Modifier.height(10.dp))
        val g = e.game
        // (Achievements first: A twice in a row must not start a game.)
        // (955: not for a game without any, and a console leads to its games.)
        val wins = e.kind == RoomKind.MASTERY || g?.raGameId != null || g?.steamAppId != null
        ChipFlow {
            if (wins) Chip("Achievements", modifier = Modifier.initialFocus()) { show.onAchievements(e) }
            if (g != null) Chip("See it in 3D", accent = !wins, modifier = if (wins) Modifier else Modifier.initialFocus()) { show.onLook(g) }
            if (g != null) Chip("Play", accent = false) { show.onPlay(g) }
            if (e.kind == RoomKind.CONSOLES) { Chip("Back", accent = false, modifier = Modifier.initialFocus()) { onBack() }; Chip("Show its games") { show.onConsole(e.console) } }
        }
    }
}

@Composable
private fun ExhibitPicture(show: MuseumShow, e: Exhibit, side: Int) {
    val from = remember(e.key) { show.picture(e) }
    Box(Modifier.size(side.dp), contentAlignment = Alignment.Center) {
        if (from != null) coil.compose.AsyncImage(from.address, null, Modifier.size((if (from.small) minOf(side, 48) else side).dp).clip(uiRounded(6.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
        else Icon(e.kind.sign, null, tint = Color(0xFFE0A830), modifier = Modifier.size((side / 2).dp))
    }
    Spacer(Modifier.width(12.dp))
}

/** X: the rooms on a plan, every exhibit as a row, and how the museum looks. L1 / R1 change the page. */
@Composable
private fun MuseumGuide(show: MuseumShow, plan: MuseumPlan, room: Int, tab: Int, asList: Boolean, onTab: (Int) -> Unit, onRoom: (Int) -> Unit, onExhibit: (Exhibit) -> Unit, onBack: () -> Unit) {
    val names = if (asList) listOf("Exhibits", "Look") else listOf("Rooms", "Exhibits", "Look")
    val at = if (asList) (tab - 1).coerceAtLeast(0) else tab
    val go = { i: Int -> onTab(if (asList) i + 1 else i) }
    val shown = if (asList) tab.coerceAtLeast(1) else tab
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                WholeWordsText("Your museum", color = ShelfTheme.colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                WholeWordsText(show.sum, color = ShelfTheme.textMuted, fontSize = 12.sp)
            }
            CloseButton(onBack)
        }
        Spacer(Modifier.height(6.dp))
        VoltTabs(names, at, Modifier.fillMaxWidth(), onSelect = go)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.weight(1f).fillMaxWidth()) {
            key(shown) {
                when (shown) {
                    0 -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MuseumMap(plan, room)
                        plan.rooms.forEach { r ->
                            MenuRow(
                                r.kind.sign, r.name,
                                listOfNotNull(if (r.id == room) "You are here" else null, if (r.id == 0) "The way in" else roomLine(r)).joinToString(" · "),
                                focusFirst = r.id == room
                            ) { onRoom(r.id) }
                        }
                    }
                    1 -> if (show.exhibits.isEmpty()) Column(Modifier.verticalScroll(rememberScrollState())) {
                        EmptyState(show.nothing.first, Icons.Filled.EmojiEvents)
                        show.nothing.second.forEach { MutedNote(it) }
                    } else LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsIndexed(show.exhibits, key = { _, e -> e.key }) { i, e ->
                            val shape = uiRounded(14.dp)
                            // (955: each row of rooms under its own name.)
                            if (i == 0 || show.exhibits[i - 1].kind != e.kind) SettingsHeading(when (e.kind) { RoomKind.PLAYED -> "Most played"; RoomKind.FINISHED -> "Finished"; RoomKind.CONSOLES -> "Consoles"; else -> "Mastered" })
                            Row(
                                Modifier.fillMaxWidth().then(if (i == 0) Modifier.initialFocus() else Modifier).voltSurface(shape).shelfClickable(shape) { onExhibit(e) }.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExhibitPicture(show, e, 44)
                                Column(Modifier.weight(1f)) {
                                    WholeWordsText(gameDisplayName(e.title), color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    FullText(if (e.kind == RoomKind.CONSOLES) e.small else e.where, color = ShelfTheme.textMuted, fontSize = 12.sp, maxLines = 2, reserve = false)
                                    (if (e.kind == RoomKind.MASTERY) MuseumContent.day(e.at) else e.line)?.let { FullText(it, color = ShelfTheme.accent, fontSize = 12.sp, reserve = false) }
                                }
                            }
                        }
                    }
                    else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) { MuseumLook(first = true) }
                }
            }
        }
        KeyHints("L1 R1" to "Page", "B" to "Back", modifier = Modifier.padding(top = 6.dp))
    }
}

private fun roomLine(r: com.shelf.launcher.museum.Room) = when {
    r.slots.isEmpty() -> "Waiting for your first mastery"
    r.kind == RoomKind.CONSOLES -> (if (r.slots.size == 1) "1 console" else "${r.slots.size} consoles") + " · " + MuseumContent.under(r)
    r.kind == RoomKind.PLAYED -> MuseumContent.under(r).orEmpty()
    else -> MuseumContent.count(r.slots.size)
}

/** The rooms from above, and you in them. */
@Composable
private fun MuseumMap(plan: MuseumPlan, room: Int) {
    val z1 = plan.rooms.maxOf { it.floor.z1 }; val z0 = plan.rooms.minOf { it.floor.z0 }
    val x0 = plan.rooms.minOf { it.floor.x0 }; val x1 = plan.rooms.maxOf { it.floor.x1 }
    val line = ShelfTheme.colors.textPrimary; val lit = ShelfTheme.accent
    // Lying on its side (the entrance on the left, the halls to the right) or standing (the halls up), whichever shows it larger.
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val tall = if (plan.rooms.any { it.turn != null }) 128.dp else 92.dp
        val lies = minOf(maxWidth / (z1 - z0), tall / (x1 - x0)) >= minOf(maxWidth / (x1 - x0), tall / (z1 - z0))
        Canvas(Modifier.fillMaxWidth().height(tall).semantics { contentDescription = "Map: you are in " + (plan.rooms.getOrNull(room)?.name ?: "the museum") }) {
            val long = if (lies) z1 - z0 else x1 - x0; val high = if (lies) x1 - x0 else z1 - z0
            val k = minOf(size.width / long, size.height / high)
            val ox = (size.width - long * k) / 2; val oy = (size.height - high * k) / 2
            fun at(x: Float, z: Float) = if (lies) Offset(ox + (z1 - z) * k, oy + (x - x0) * k) else Offset(ox + (x - x0) * k, oy + (z - z0) * k)
            plan.rooms.forEach { r ->
                val p = at(r.floor.x0, r.floor.z0); val q = at(r.floor.x1, r.floor.z1)
                val a = Offset(minOf(p.x, q.x), minOf(p.y, q.y)); val box = Size(kotlin.math.abs(p.x - q.x), kotlin.math.abs(p.y - q.y))
                val here = r.id == room
                drawRoundRect(if (here) lit.copy(alpha = 0.28f) else line.copy(alpha = 0.10f), a, box, CornerRadius(3.dp.toPx()))
                drawRoundRect(if (here) lit else line.copy(alpha = 0.45f), a, box, CornerRadius(3.dp.toPx()), style = androidx.compose.ui.graphics.drawscope.Stroke(1.2.dp.toPx()))
                r.slots.forEach { s -> drawCircle(Color(0xFFE0A830), (0.42f * k).coerceIn(1.5.dp.toPx(), 4.dp.toPx()), at(s.x + s.nx * 0.7f, s.z + s.nz * 0.7f)) }
            }
            plan.doors.forEach { d ->
                val w = MuseumPlan.DOOR_W / 2; val (ax, az) = d.at(-w, MuseumPlan.WALL / 2); val (bx, bz) = d.at(w, MuseumPlan.WALL / 2)
                drawLine(line.copy(alpha = 0.8f), at(ax, az), at(bx, bz), 2.dp.toPx())
            }
        }
    }
}

/** The museum's own settings: here in the guide and in Settings. */
@Composable
internal fun MuseumLook(first: Boolean = false) {
    ShelfCard {
        SectionLabel("Rooms")
        MuseumStyle.values().forEachIndexed { i, s ->
            Box(if (first && i == 0) Modifier.initialFocus() else Modifier) { RadioLine(s.label, Features.museumStyle.state.value == s, s.line) { Features.museumStyle.value = s } }
        }
    }
    YourHandheldCard()
    ShelfCard {
        SwitchRow(Icons.Filled.EmojiEmotions, "Volt in the museum", "On its stand in the entrance hall, and as you when you look from behind", Features.museumVolt.state.value, { Features.museumVolt.value = it })
        Spacer(Modifier.height(8.dp))
        if (Features.museumVolt.state.value) SwitchRow(Icons.Filled.Visibility, "Look from behind Volt", "Off: through your own eyes. Y changes it while you walk", Features.museumThird.state.value, { Features.museumThird.value = it })
        if (Features.museumVolt.state.value) Spacer(Modifier.height(8.dp))
        SwitchRow(Icons.Filled.ViewInAr, "Plain list instead of rooms", "The same exhibits as rows, nothing to walk through", Features.museumList.state.value, { Features.museumList.value = it })
    }
    ShelfCard {
        SectionLabel("How it is drawn")
        Features.MuseumQuality.values().forEach { q -> RadioLine(q.label, Features.museumQuality.state.value == q, q.line) { Features.museumQuality.value = q } }
    }
}
