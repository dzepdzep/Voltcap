package com.shelf.launcher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.launch
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game

/*
 * Home layout › Game shelf (update 90): the category as a bookcase. Every game stands on a shelf showing only its spine
 * (the console's real spine from the template pack, the game's name running up it; a plain spine with the console's
 * logo where there's none). How many shelves there are follows from how many games you have: a few games stand tall on
 * one shelf, a big library fills up to three and the bookcase scrolls up and down. Moving pulls the game you're on
 * out of the shelf: it slides up, turns to show its front (or its 3D box from the side) and then bobs and turns
 * gently while you rest on it. ◀ ▶ go along the shelves, ▲ ▼ to the shelf above / below.
 */

/** The current bookcase, for the D-pad (▲ ▼ go to the nearest spine on the shelf above / below). */
internal object ShelfHome {
    /** Shelf of each game and the middle of its spine (dp, along the shelf). */
    @Volatile var rowOf: IntArray = IntArray(0)
    @Volatile var centerOf: FloatArray = FloatArray(0)

    /** The game on the next shelf [dir] (+1 down, −1 up) nearest to the one you're on, or null at the end. */
    fun vertical(focus: Int, dir: Int): Int? {
        val rows = rowOf
        if (focus !in rows.indices) return null
        val target = rows[focus] + dir
        val x = centerOf.getOrNull(focus) ?: return null
        var best: Int? = null
        var bestD = Float.MAX_VALUE
        for (i in rows.indices) if (rows[i] == target) {
            val d = kotlin.math.abs((centerOf.getOrNull(i) ?: continue) - x)
            if (d < bestD) { bestD = d; best = i }
        }
        return best
    }
}

/** One spine's place on the bookcase. */
private class ShelfSlot(val row: Int, val x: Dp, val w: Dp, val h: Dp)

private class ShelfPlan(val slots: List<ShelfSlot>, val rows: Int, val rowH: Dp, val rowW: List<Dp>)

/**
 * A spine stands this wide for its height (the pack's own spine shape, else a slim case). Update 124: never wider than
 * a tenth of its height (the cartridge consoles' cardboard spines stood out as chunky blocks; update 126: up to
 * SPINE_MAX_ASPECT, your pack's chunkiest).
 */
private fun spineAspect(platform0: String): Float = sidesAspect(platform0) ?: RealSpineShape.of(platform0) ?: (LookStyles.spinePlatform(platform0) ?: platform0).let { platform -> // (Update 228, #18: the spine picked for all)
    // (Update 126: your own console spine's shape first, so its picture fills the slot as it is.)
    (if (Features.coverTemplates.state.value || MediaCovers.own(platform) != null) CustomSpines.of(platform)?.aspect ?: MediaCovers.of(platform)?.shelfSpineAspect() else null)?.coerceIn(0.05f, SPINE_MAX_ASPECT) ?: 0.085f }

/** 879: the console's real thickness while its sides are laid out like the real ones (CaseSpines): a cardboard box's side isn't squeezed. */
private fun sidesAspect(platform: String): Float? =
    if (!CaseSpines.on || !CaseSpines.covers(platform) || LookStyles.spineForAll() || Features.spinesOwn.state.value) null
    else CaseCatalog.of(platform, CaseCatalog.regionOf(""))?.depth?.coerceIn(0.05f, 0.26f)

/** Update 330: [spineAspect] for the Cardboard box's spines (StyleCardboardBox.kt). */
internal fun shelfSpineAspect(platform: String): Float = spineAspect(platform)

/** Update 126: the shape of [platform]'s own console spine (null: none), for the same-height shelves too. */
private fun customSpineAspect(platform0: String): Float? = sidesAspect(platform0) ?: (LookStyles.spinePlatform(platform0) ?: platform0).let { platform ->
    if (Features.coverTemplates.state.value || MediaCovers.own(platform) != null)
        // (Update 338: as slim as the console's real spines — RealSpineShape.)
        CustomSpines.of(platform)?.let { RealSpineShape.of(platform0) ?: it.aspect }?.coerceIn(0.05f, SPINE_MAX_ASPECT) else null }

/**
 * Lays the games out on shelves [width] wide: tries one shelf, then two, then three (each shorter, so more spines fit),
 * and takes the first that holds them all; past three shelves the bookcase scrolls.
 */
private fun planShelves(games: List<Game>, width: Dp, height: Dp, real: Boolean, stand: Features.ShelfStand): ShelfPlan {
    // (Update 487, K1: Layout options › Game spacing scales the gap; 100 % is the standard one.)
    val gap = when (stand) { Features.ShelfStand.SPINES -> 2.dp; Features.ShelfStand.FRONTS -> 8.dp; Features.ShelfStand.ANGLED -> 4.dp } *
        (Features.shelfSpacing.value / 100f)
    val maxMm = if (real) games.maxOfOrNull { realCaseMm(it.platform)?.second ?: 190f } ?: 190f else 190f
    var plan: ShelfPlan? = null
    // The R1 Size tile (update 104): taller or shorter shelves.
    val sizeK = GameSize.scale(com.shelf.launcher.data.HomeLayout.SHELF)
    for (k in 1..3) {
        val rowH = (height / k).coerceAtMost(230.dp * sizeK).coerceAtMost(height)
        val spineH = rowH * 0.84f
        val slots = ArrayList<ShelfSlot>(games.size)
        val rowW = ArrayList<Dp>()
        var row = 0
        var x = 0.dp
        for (g in games) {
            val h = if (real) spineH * ((realCaseMm(g.platform)?.second ?: 190f) / maxMm).coerceIn(0.45f, 1f) else spineH
            // (Update 126: a console spine of your own gets a slot of its own shape — it was cut at the sides to fit.)
            // (Update 393: real sizes take the thickness the 3D case has — CaseThickness — so a case keeps its width when pulled out.)
            val spineW = if (real) (h * CaseThickness.orElse(g, spineAspect(g.platform))).coerceIn(CaseThickness.MIN_SPINE_DP.dp, 48.dp) // (393: the old 12 dp floor made a short case's slot 2-3 times its spine)
                else customSpineAspect(g.platform)?.let { (spineH * it).coerceIn(10.dp, 48.dp) } ?: (spineH * 0.09f).coerceIn(14.dp, 26.dp)
            val frontW = h * pulledAspect(g.platform, false)
            val w = when (stand) {
                Features.ShelfStand.SPINES -> spineW
                Features.ShelfStand.FRONTS -> frontW
                // The spine and the front both turned (35° / 55°): about this wide seen from the front.
                Features.ShelfStand.ANGLED -> spineW * ANGLE_SPINE + frontW * ANGLE_FRONT
            }
            if (x > 0.dp && x + w > width) { rowW += x - gap; row++; x = 0.dp }
            slots += ShelfSlot(row, x, w, h)
            x += w + gap
        }
        rowW += (x - gap).coerceAtLeast(0.dp)
        plan = ShelfPlan(slots, row + 1, rowH, rowW)
        if (row + 1 <= k) break
    }
    return plan!!
}

@Composable
internal fun StyleShelf(c: StyleCtx, modifier: Modifier) {
    // Plain if / else (an early return would unbalance Compose's groups).
    if (c.games.isEmpty()) StyleEmpty(modifier) else StyleShelfBody(c, modifier)
}

@Composable
private fun StyleShelfBody(c: StyleCtx, modifier: Modifier) {
    // (QA, 12 Nov: tell shelf3d_qa.sh the Game shelf is composed - it records nothing and sends no move until it is AND the
    // profile picker's own mark (voltcap_qa_screen) is not PICKER. Only a log line: the home is composed under the picker, so
    // writing the mark here hid the picker on the Flip 2 - the mark stays the picker's.)
    androidx.compose.runtime.DisposableEffect(Unit) {
        QaTrace.event("screen", "SHELF")
        onDispose { QaTrace.event("screen", "SHELF-gone") }
    }
    val real = Features.shelfRealSizes.state.value
    val select by rememberUpdatedState(c.actions.select)
    val open by rememberUpdatedState(c.actions.open)
    val look = Features.shelfLook.state.value
    Box(modifier.fillMaxSize()) {
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        val fullH = maxHeight
        val headerH = 34.dp
        // (894, the largest text: the line under the name was cut)
        val footerH = maxOf(44.dp, reservedLinesHeight(15.sp, fontWeight = FontWeight.SemiBold) + reservedLinesHeight(11.sp) + 4.dp)
        val areaH = (maxHeight - headerH - footerH).coerceAtLeast(120.dp)
        val areaW = maxWidth
        val games = c.games
        val templates = Features.coverTemplates.state.value // the spine widths follow the cover templates
        val stand = Features.shelfStand.state.value
        // (Update 228, #18: laid out again when one case or spine is picked for every game — their shapes set the slots.)
        val plan = remember(games, real, areaW, areaH, templates, stand, Features.layoutScale.state.value, com.shelf.launcher.data.Packs.version.intValue,
            Features.caseStyle.state.value, Features.spineStyle.state.value, Features.shelfSpacing.state.value) { planShelves(games, areaW, areaH, real, stand) }
        // (Update 130: worked out once per plan, not on every redraw — with hundreds of games that added up.)
        val rowOf = remember(plan) { IntArray(plan.slots.size) { plan.slots[it].row } }
        // Each shelf is centred in the room: the keys ▲ / ▼ look for the neighbour above / below with that offset.
        val centerOf = remember(plan, areaW) {
            FloatArray(plan.slots.size) {
                val sl = plan.slots[it]
                (((areaW - plan.rowW[sl.row]) / 2).coerceAtLeast(0.dp) + sl.x + sl.w / 2).value
            }
        }
        // The games on each shelf (update 130: it used to look through every game for every shelf, on every frame).
        val slotsByRow = remember(plan) {
            val lists = Array(plan.rows) { ArrayList<Int>() }
            plan.slots.forEachIndexed { i, sl -> if (sl.row in lists.indices) lists[sl.row].add(i) }
            lists
        }
        SideEffect {
            ShelfHome.rowOf = rowOf
            ShelfHome.centerOf = centerOf
        }
        val visibleRows = minOf(plan.rows, ((areaH / plan.rowH) + 0.01f).toInt().coerceAtLeast(1))
        val focusRow = plan.slots.getOrNull(c.focus)?.row ?: 0
        // Update 156: with Endless on and more shelves than fit, the bookcase goes on round: after the last shelf the first
        // ones come again, and the shelf you're on is counted on (its "lap" round the bookcase, from EndlessRow.kt's place
        // on the endless row), so going past the last game to the first scrolls on by one shelf like any step instead of
        // racing back to the top. When every shelf fits there's nothing to scroll: going round is just the next pull-out.
        val loopV = rememberLoopFocus(c)
        // (Update 226, #105: with just one shelf more than fit, a part-shown shelf at the top and the bottom could be the
        // same one — two more than fit means every shelf in view is a different one.)
        val scrolls = loopRowOn(c) && plan.rows >= visibleRows + 2
        val lap = if (scrolls) Math.floorDiv(loopV, games.size) else 0
        val focusVRow = focusRow + lap * plan.rows
        // Scrolls so the shelf you're on stays in view (in the middle once there are more shelves than fit).
        val scroll = remember { Animatable(0f) }
        // (Update 156: whether the bookcase was going round the last time it moved, so only that can jump; without Endless
        // it glides as it always did.)
        val wentRound = remember { booleanArrayOf(false) }
        LaunchedEffect(focusVRow, plan.rows, visibleRows, scrolls) {
            val target = if (scrolls) focusVRow - (visibleRows - 1) / 2f
                else (focusRow - (visibleRows - 1) / 2f).coerceIn(0f, (plan.rows - visibleRows).toFloat().coerceAtLeast(0f))
            // (Update 156: a long way round, e.g. Endless switched on / off after a few laps, jumps instead of racing.)
            val jump = kotlin.math.abs(scroll.value - target) > plan.rows && (scrolls || wentRound[0])
            wentRound[0] = scrolls
            if (jump) scroll.snapTo(target)
            else scroll.animateTo(target, tween(320, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)))
        }
        // Few shelves: the bookcase sits in the middle of the room.
        val usedH = plan.rowH * visibleRows
        val top = headerH + ((areaH - usedH) / 2).coerceAtLeast(0.dp)

        // Header: the category and how many games.
        Row(Modifier.fillMaxWidth().height(headerH).clearOfStatus() /* (894, D908: a console's whole name ran under the clock) */, verticalAlignment = Alignment.CenterVertically) {
            // (Update 315: off for this layout — Categories tile / Settings — no caption.)
            if (CategoryTitle.captionOn(c.state.appearance)) {
            CategoryTitle.Native() // (Update 212: the layout's own category title.)
            FullText(c.categoryLabel, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f, fill = false), style = nameTextStyle(com.shelf.launcher.data.NameBackdrop.SHADOW))
            Spacer(Modifier.width(8.dp))
            }
            Text(games.size.toString(), color = ShelfTheme_accent(), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        // The pull-out of the game you're on (update 102), like taking a case off a real shelf: 0 = on the shelf, 1 = out
        // and facing you. First it slides up out of its gap, then it turns from its spine to its front while it comes
        // forward. The game you left goes back the same way, the other way round, at the same time.
        val pull = remember { Animatable(0f) }
        // Update 156: which lap of the endless bookcase the game coming out is on (always 0 without it).
        var shownKey by remember { mutableStateOf<String?>(null) }
        var shownLap by remember { mutableStateOf(0) }
        // Update 228 (#17): the games going back, each with its own motion, run apart from the pull-out. One shared
        // "going back" was started inside the pull-out's effect, so the next step (within ~0.3 s, e.g. holding the D-pad)
        // cancelled it: the game going back vanished in one frame and its spine stood back in the shelf at once; the same
        // index looked up in a new category made a random spine there lift; going back to a game still on its way in
        // snapped it in and pulled it out from nothing again; and it went back in 320 ms eased, against 620 ms out.
        // Now: by game, never cut off, at the pull-out's own pace the other way round, and a game you come back to while
        // it's going in comes out again from where it is.
        val backs = remember { androidx.compose.runtime.mutableStateListOf<ShelfBack>() }
        val backScope = androidx.compose.runtime.rememberCoroutineScope()
        val indexOf = remember(games) { HashMap<String, Int>(games.size * 2).also { m -> games.forEachIndexed { i, g -> m.putIfAbsent(g.stableKey, i) } } }
        LaunchedEffect(c.focus, games) {
            val focusKey = games.getOrNull(c.focus)?.stableKey
            val leaving = shownKey
            var from = 0f
            if (leaving == null || leaving !in indexOf) {
                // A new category or list: nothing of it is out yet.
                backs.clear()
            } else if (leaving == focusKey && shownLap == lap) {
                // The same game (its art came in, the list was redone): it stays where it is.
                from = pull.value
            } else if (pull.value > 0f) {
                backs.removeAll { it.key == leaving }
                val b = ShelfBack(leaving, shownLap, Animatable(pull.value))
                backs += b
                backScope.launch {
                    b.a.animateTo(0f, tween((620 * b.a.value).toInt().coerceAtLeast(80), easing = LinearEasing))
                    backs.remove(b)
                }
            }
            // Back to a game that's still on its way in: it comes out again from there.
            backs.firstOrNull { it.key == focusKey && it.lap == lap }?.let { b -> from = b.a.value; backs.remove(b) }
            shownKey = focusKey
            shownLap = lap
            pull.snapTo(from)
            // (884, D866: with the key held every step cut the pull off in its first 10 ms and the whole shelf stood still. The case
            // you pass now rises a little at once and sinks back; the full pull-out comes when you let go.)
            if (from < SHELF_HELD && StepPace.held()) {
                pull.animateTo(SHELF_HELD, tween(45, easing = LinearEasing))
                kotlinx.coroutines.delay(130)
                from = SHELF_HELD
            }
            if (from <= 0f) kotlinx.coroutines.delay(40)
            if (from < 1f) pull.animateTo(1f, tween((620 * (1f - from)).toInt().coerceAtLeast(1), easing = LinearEasing))
        }
        // Update 156: the shelf (counted on round the endless bookcase) a game going back stands on.
        fun backVRow(b: ShelfBack): Int = (indexOf[b.key]?.let { plan.slots.getOrNull(it)?.row } ?: -1) + b.lap * plan.rows
        // Update 513 (owner: "the next game's picture flashes before its case moves"; seen frame by frame on the RP Nova): the
        // focus moves in the frame the key arrives, but the effect above only takes the new game over after that frame is
        // composed — so for one frame the NEW game was drawn at the OLD game's pull (fully out, at its own place) while the
        // game you left stood back in the shelf, then both jumped back and the move started. Until the effect has run, the
        // frame now shows exactly what the effect is about to start from: the new game at its own pull (0, or where it was
        // on its way back) and the game you left still at its pull, as the first frame of its way back.
        val focusKeyNow = games.getOrNull(c.focus)?.stableKey
        fun focusPending(): Boolean = focusKeyNow != shownKey || lap != shownLap
        // (A helper: read in the spines' layers and by Pulled, where pull.value was read before.) qa-ok: GLIDE-COMPOSE
        fun focusPull(): Float = // qa-ok: GLIDE-COMPOSE
            if (!focusPending()) pull.value else backs.firstOrNull { it.key == focusKeyNow && it.lap == lap }?.a?.value ?: 0f
        /** The game you just left, until the effect has made it a [ShelfBack] (drawn at the pull it still has). */
        fun pendingBack(): ShelfBack? {
            if (!focusPending()) return null
            val k = shownKey ?: return null
            if (k == focusKeyNow || k !in indexOf || pull.value <= 0f || backs.any { it.key == k }) return null
            return ShelfBack(k, shownLap, pull)
        }
        /** How far [i], on shelf [r] (counted on round the endless bookcase), is pulled out right now. */
        fun pulled(i: Int, r: Int): Float {
            if (i == c.focus && r == focusVRow) return focusPull()
            pendingBack()?.let { pb -> if (games.getOrNull(i)?.stableKey == pb.key && r == backVRow(pb)) return pb.a.value }
            if (backs.isEmpty()) return 0f
            val k = games.getOrNull(i)?.stableKey ?: return 0f
            for (b in backs) if (b.key == k && r == backVRow(b)) return b.a.value
            return 0f
        }
        // Update 136: the games either side make room for the one pulled out (half its front's width each way), so its
        // front no longer hides the spines next to it; they close up again as it goes back.
        val sideOut = Features.shelfPulled.state.value == Features.ShelfPulled.SIDE
        // (Update 156: [r] / [fromRow] are the shelves counted on round the endless bookcase; without it, the shelves.)
        fun makeRoom(i: Int, r: Int, from: Int, fromRow: Int, p: Float, closing: Boolean = false, start: Float = 0f): Dp {
            if (from !in games.indices || i == from || p <= 0f) return 0.dp
            val sf = plan.slots.getOrNull(from) ?: return 0.dp
            if (plan.slots.getOrNull(i) == null || r != fromRow) return 0.dp
            val bigW = (plan.rowH * 0.9f).coerceAtMost(areaH * 0.7f) * pulledAspect(games[from].platform, sideOut)
            // (Sprint 525, the shared slot jump: the game coming out stood aside for the game going back and slid ~120-170 px
            // into its own place in the fastest third of that game's way back. It now slides across the whole way back -
            // shelfClose - while the rest of the shelf closes the gap as before.)
            // Update 826 (D559): the spines past both games - the one going back and the one coming out - stand aside for either of
            // them, so there the room is handed over, always adding up to one gap. Two gaps, each on its own curve, closed the
            // whole rest of the shelf by up to ~50 px and opened it again on every single press. Everything on one smoothstep.
            val k = if (closing && fromRow == focusVRow && i != c.focus && (i < from) == (i < c.focus)) shelfHandOver(p, start, focusPull())
                else shelfClose(p)
            val push = ((bigW - sf.w) / 2 + 6.dp).coerceAtLeast(0.dp) * k
            return if (i < from) -push else push
        }
        /** Sprint 525: where the shelf draws slot [i] on shelf [r] right now, sideways (the room it makes for games out). */
        fun slotRoom(i: Int, r: Int): Dp {
            // (954: a shelf nothing comes out of doesn't read the pull at all: its spines aren't placed again on every frame of it)
            var room = if (r != focusVRow) 0.dp else makeRoom(i, r, c.focus, focusVRow, focusPull())
            // (Only the game you just left hands its room over to the one coming out; one from a press before just closes.)
            val last = backs.lastOrNull()
            for (b in backs) if (backVRow(b) == r) room += makeRoom(i, r, indexOf[b.key] ?: -1, backVRow(b), b.a.value, closing = true, start = if (b === last) b.start else 0f)
            pendingBack()?.let { pb -> room += makeRoom(i, r, indexOf[pb.key] ?: -1, backVRow(pb), pb.a.value, closing = true) }
            return room
        }

        val moves = remember { ShelfMoves() }
        // (made anew with every composition on purpose: they close over the game you're on now)
        moves.out = @androidx.compose.runtime.DontMemoize { i, r -> pulled(i, r) }
        moves.room = @androidx.compose.runtime.DontMemoize { i, r -> slotRoom(i, r) }
        val tap = remember { { i: Int -> if (i == GridHome.focus) open() else select(i) } }

        // (Update 229, #94: the shelves end above the footer — a shelf more than fit stood half behind the game's name and
        // console there, its spines running through the text.)
        // (Update 329, seen on the AYN Thor: with the bookcase scrolled — Endless, many shelves — the shelf above the
        // ones in view slid up into the header, its spines standing over the category's name and count. They end under
        // the header now too.)
        Box(Modifier.fillMaxSize().clipToBounds().drawWithContent {
            clipRect(top = headerH.toPx().coerceAtMost(size.height), bottom = (size.height - footerH.toPx()).coerceAtLeast(0f)) { this@drawWithContent.drawContent() }
        }) { // (update 394: the shelf structure never slides / fades with a category change)
            // Shelves (boards) and their spines.
            // Update 130 (lag going over many games): the scroll is read where things are placed, not while composing, so
            // a scroll no longer rebuilds every shelf and spine on every frame; only a new shelf coming into view does.
            val firstRow by remember { androidx.compose.runtime.derivedStateOf { kotlin.math.floor(scroll.value).toInt() - 1 } }
            // (826, D563: picked before the loop - an `if` / `continue` around a key gives every pass its own group, and Compose made them all again.)
            for (r in (firstRow..(firstRow + visibleRows + 2)).filter { r -> scrolls || r in 0 until plan.rows }) {
                // Update 156: [r] counts on round the endless bookcase; [pr] is the shelf of the plan it shows.
                val pr = if (scrolls) r.mod(plan.rows) else r
                val rowLeft = ((areaW - plan.rowW[pr]) / 2).coerceAtLeast(0.dp)
                key(r) {
                // (0.6.15: each shelf — its board and its games — is one kept layer: the bookcase was ~150 separate
                // pictures on every frame; now the shelves that don't change are one picture each. [lift] leaves room
                // above for a game being pulled out, and below for the board's shadow.)
                val lift = plan.rowH * 0.5f
                Box(
                    Modifier
                        .offset { IntOffset(0, (top + plan.rowH * (r - scroll.value) - lift).roundToPx()) }
                        .fillMaxWidth()
                        .height(lift + plan.rowH + 10.dp)
                        .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                ) {
                ShelfBoard(look, Modifier.offset { IntOffset(0, lift.roundToPx()) }.fillMaxWidth().height(plan.rowH))
                // (0.6.15: a shelf that comes in out of sight — the one past the edge, ready for the next move — puts its
                // games up a few per frame instead of all in one: going to another shelf used to hold one frame for
                // ~125 ms (Odin 2 Portal, All games) while a whole shelf of spines was built. Shelves on screen, as on
                // opening the layout or a new category, still appear at once.)
                val rowSlots = slotsByRow[pr]
                var shown by remember(plan) {
                    // (Read without subscribing: the scroll must not recompose the shelves on every frame — update 130.)
                    val sc = androidx.compose.runtime.snapshots.Snapshot.withoutReadObservation { kotlin.math.floor(scroll.value).toInt() }
                    val onScreen = r >= sc && r < sc + visibleRows + 1
                    androidx.compose.runtime.mutableIntStateOf(if (onScreen) rowSlots.size else 0)
                }
                if (shown < rowSlots.size) LaunchedEffect(plan) {
                    while (shown < rowSlots.size) {
                        androidx.compose.runtime.withFrameNanos { }
                        shown = (shown + 6).coerceAtMost(rowSlots.size)
                    }
                }
                for (i in rowSlots.take(shown)) {
                    val s = plan.slots[i]
                    val g = games[i]
                    key(g.stableKey) {
                        // (954: one skippable piece per spine. A step made all of them again - with a big library full shelves of them,
                        // twice the work of a step with 100 games - though nothing on them changes: what moves is read in their layers, [moves].)
                        StandingCase(g, c.cover(g), c.state.physicalMedia[g.stableKey], i, r, s, stand, plan, rowLeft, lift, areaW, moves, tap)
                    }
                }
                }
                }
            }

            // The pulled-out game(s), in front of everything: from the raised spine's place round to its front, then it bobs.
            @Composable
            fun Pulled(index: Int, progress: () -> Float, resting: Boolean, vrow: Int) {
                // (Update 130: read here, so the pull-out's animation redraws only the game coming out, not the whole shelf.)
                val p = progress()
                val s = plan.slots.getOrNull(index) ?: return
                val g = games.getOrNull(index) ?: return
                if (s.row !in 0 until plan.rows) return
                // (Batch 523: [spin] turns it round at the shelf's size, then [turn] brings it forward and up to size.)
                val spin = shelfTurn(p)
                val turn = shelfGrow(p)
                // (Shelf 3D work: the pulled-out case as one rigid 3D case, when on - ShelfCase3D.kt. While it is still being
                // made it is drawn invisibly and the flat path below carries on; it takes over only before the turn starts.)
                // (Hardware QA, 12 Nov: only where the 3D case draws the shelf's own pictures - Shelf3D.sameArtSources.)
                if (Shelf3D.enabled && stand == Features.ShelfStand.SPINES && Features.shelfPulled.state.value != Features.ShelfPulled.SIDE && p > 0f &&
                    Shelf3D.sameArtSources(g.platform, c.state.physicalMedia[g.stableKey])) {
                    val rowTop3 = top + plan.rowH * (vrow - scroll.value)
                    val rowLeft3 = ((areaW - plan.rowW[s.row]) / 2).coerceAtLeast(0.dp)
                    // (Hardware QA, 12 Nov: the case's place at rest is the flat path's - a box bigH tall at the console's front
                    // shape - and its front is the scan at the very shape the shelf shows it in that box (ScanCase: scanShown),
                    // never cut to the console's case shape: on the Flip 2 a portrait scan lost its title band.)
                    val box3 = pulledAspect(g.platform, false)
                    val bigH3 = (plan.rowH * 0.9f).coerceAtMost(areaH * 0.7f)
                    val bigW3 = bigH3 * box3
                    val endX3 = (rowLeft3 + s.x + s.w / 2 - bigW3 / 2).coerceIn(0.dp, (areaW - bigW3).coerceAtLeast(0.dp))
                    val endY3 = (rowTop3 + plan.rowH * 0.9f - bigH3 - plan.rowH * 0.06f).coerceIn(top - 10.dp, (fullH - footerH - bigH3).coerceAtLeast(0.dp))
                    val cp3 = LookStyles.casePlatform(g.platform) ?: g.platform
                    val scan3 = BoxTexture.front(c.state.physicalMedia[g.stableKey], g.platform)
                    val scanAspect3 = MediaCovers.used(cp3)?.frontAspect ?: realCaseMm(cp3)?.let { it.first / it.second } ?: 0.7f
                    // (Its shape measured before it takes over - a shape learnt mid-pull would change the case's size.)
                    val shapeKnown3 = scan3 != null && CoverAspects.rawOf(scan3) != null
                    if (scan3 != null && !shapeKnown3) {
                        val probe = rememberSoftBitmap(scan3, 256, trim = false)
                        androidx.compose.runtime.LaunchedEffect(probe) { probe?.let { CoverAspects.note(scan3, it.width.toFloat(), it.height.toFloat()) } }
                    }
                    val shape3 = if (scan3 != null) scanShown(scan3, scanAspect3, null).second else box3
                    val frontH3 = if (shape3 <= box3) bigH3 else bigH3 * box3 / shape3
                    // (A scan far from the real case's shape would be cut by Case3D: the shelf's own path for it.)
                    val caseAspect3 = remember(g.stableKey, g.platform, Features.caseRegion.state.value, LookStyles.casePlatform(g.platform)) { CaseCatalog.forGame(g)?.aspect }
                    // (Hardware QA, Flip 2, 12 Nov - the "40 degree pop": while the game you left goes back, the shelf moves this
                    // game's slot aside to make room for it (makeRoom - the spine layer above draws it there). The 3D case took
                    // the slot's place without that shift, ~170 px to the left over the case going back, so its first frames were
                    // hidden behind that case and it was first seen half turned somewhere else. It now starts from the slot
                    // exactly where the shelf draws it - the same sum as the spine layer's translationX - and the shift eases out
                    // with the case going back, as the slot's own does.)
                    val room3 = slotRoom(index, vrow)
                    if (!shapeKnown3 || Shelf3D.shapeAgrees(shape3, caseAspect3)) if (ShelfPulled3D(c, g, p, resting,
                            slotCx = rowLeft3 + s.x + s.w / 2 + room3, slotBottom = rowTop3 + plan.rowH * 0.9f, slotW = s.w, slotH = s.h,
                            bigCx = endX3 + bigW3 / 2, bigTop = endY3 + (bigH3 - frontH3) / 2, bigH = frontH3, shape = shape3,
                            shapeKnown = shapeKnown3, open = { open() })) return
                }
                if (spin <= 0f) return
                // (Update 156: [vrow] is its shelf counted on round the endless bookcase; without it, its own shelf.)
                val rowTop = top + plan.rowH * (vrow - scroll.value)
                val rowLeft = ((areaW - plan.rowW[s.row]) / 2).coerceAtLeast(0.dp)
                val side = Features.shelfPulled.state.value == Features.ShelfPulled.SIDE
                val frontAspect = pulledAspect(g.platform, side)
                // 25 % smaller than before (it was 1.18 × the shelf's height).
                val bigH = (plan.rowH * 0.9f).coerceAtMost(areaH * 0.7f)
                val bigW = bigH * frontAspect
                // It starts where it stood, raised (a spine: the front at the same height, centred on it; a turned case:
                // its front part) and ends a little above its shelf.
                val startH = s.h
                val startW = when (stand) { Features.ShelfStand.FRONTS -> s.w; else -> startH * frontAspect }
                // (Sprint 525, the shared slot jump: the flat case came out at its slot's place WITHOUT the room the shelf was
                // still making there for the game going back - its spine stood up to ~170 px further along, so the case
                // appeared beside it. It follows its slot now, as the spine layer draws it - slotRoom, as the 3D case does.)
                val room = slotRoom(index, vrow)
                val startX = room + when (stand) {
                    Features.ShelfStand.SPINES -> rowLeft + s.x + s.w / 2 - startW / 2
                    Features.ShelfStand.FRONTS -> rowLeft + s.x
                    Features.ShelfStand.ANGLED -> rowLeft + s.x + s.w - startW
                }
                // The angle it comes round from: edge-on for a spine, its turned angle for a turned case, none facing forward.
                val fromAngle = when (stand) { Features.ShelfStand.SPINES -> -90f; Features.ShelfStand.FRONTS -> 0f; Features.ShelfStand.ANGLED -> ANGLE_FRONT_DEG }
                val startY = rowTop + plan.rowH * 0.9f - s.h - s.h * PULL_LIFT
                val endX = (rowLeft + s.x + room + s.w / 2 - bigW / 2).coerceIn(0.dp, (areaW - bigW).coerceAtLeast(0.dp))
                val endY = (rowTop + plan.rowH * 0.9f - bigH - plan.rowH * 0.06f).coerceIn(top - 10.dp, (fullH - footerH - bigH).coerceAtLeast(0.dp))
                val w = startW + (bigW - startW) * turn
                val h = startH + (bigH - startH) * turn
                // (Update 228, #17: the bob carries on, fading out with the turn, while the game goes back — it stopped
                // dead the moment you moved on, a jump of up to 14° and 3 % of its height.)
                // Update 510 (owner: Game shelf at rest kept the GT78 drawing 60 frames a second, ~35 % CPU): ~10 s without input
                // (HomeIdle.settled, with Save power when idle) — or the home covered by Settings / the drawer — the bob eases
                // to its rest pose and its clock is dropped, so nothing redraws; the first press brings it back from that same
                // pose (the clock restarts at 0, where both bob and turn are at rest) with the swing easing in — no jump.
                val settle = resting && (HomeIdle.settled || LocalSceneCovered.current)
                val bobAmp = androidx.compose.animation.core.animateFloatAsState(
                    if (settle) 0f else 1f, androidx.compose.animation.core.tween(if (settle) SHELF_BOB_SETTLE_MS else SHELF_BOB_RESUME_MS), label = "bobAmp"
                )
                val bobAtRest by remember { androidx.compose.runtime.derivedStateOf { bobAmp.value <= 0f } }
                val bob = if (Features.shelfBob.state.value && (!resting || p >= 0.999f) && !(settle && bobAtRest)) rememberShelfBob() else null
                val bobK = if (resting) 1f else turn
                // Update 501: its shadow on the board under it — the case is held a little above its shelf, and with only the
                // graphics-layer shadow round its edges it read as a flat picture pasted over the shelf. A soft oval on the
                // board, growing with the pull, sets it apart from its neighbours. Drawn once per frame of the pull only (it
                // follows the same [turn]); the board itself and the spines are untouched.
                val boardY = rowTop + plan.rowH * 0.9f
                val shadowW = w * 1.08f
                val shadowH = (plan.rowH * 0.07f).coerceAtLeast(6.dp)
                // (Batch 523: while it turns, the front sits beside its spine — shelfBoxFaces — then slides to its own middle.)
                val faceShift = if (stand == Features.ShelfStand.SPINES) with(androidx.compose.ui.platform.LocalDensity.current) {
                    shelfBoxFaces(spin, s.w.toPx(), startW.toPx()).second.toDp()
                } else 0.dp
                val caseX = startX + (endX - startX) * turn + faceShift
                Box(
                    Modifier
                        .offset { IntOffset((caseX + (w - shadowW) / 2).roundToPx(), (boardY - shadowH * 0.55f).roundToPx()) }
                        .size(shadowW, shadowH)
                        .drawBehind {
                            val a = pulledShadowAlpha(turn, Features.shelfLook.state.value)
                            if (a > 0f) drawOval(Brush.radialGradient(
                                0f to Color.Black.copy(alpha = a), 0.55f to Color.Black.copy(alpha = a * 0.45f), 1f to Color.Transparent,
                                center = center, radius = size.width / 2f
                            ), size = size)
                        }
                )
                Box(
                    Modifier
                        .offset { IntOffset(caseX.roundToPx(), (startY + (endY - startY) * turn).roundToPx()) }
                        .size(w, h)
                        .then(if (resting) Modifier.focusedCard() else Modifier).qaLitGame(resting, g) // (777b: the walk reads which game is pulled out)
                        .graphicsLayer {
                            // Comes round from edge-on (its spine side) to facing you, then (resting) bobs and turns gently.
                            val amp = bobK * bobAmp.value
                            rotationY = (if (stand == Features.ShelfStand.SPINES) SPINE_SIDE * 90f else fromAngle) * (1f - spin) + (bob?.let { 14f * amp * kotlin.math.sin(it.second.value * 2f * Math.PI.toFloat()) } ?: 0f)
                            translationY = bob?.let { -size.height * 0.03f * amp * (0.5f - 0.5f * kotlin.math.cos(it.first.value * 2f * Math.PI.toFloat())) } ?: 0f
                            cameraDistance = 14f * density
                            // A soft shadow grows under it as it comes off the shelf.
                            shadowElevation = 14f * density * turn
                            shape = RoundedCornerShape(3.dp)
                            flatTextFor3d() // Update 177: drawn flat, then turned (Android 13 text cache)
                        }
                        .then(if (resting) Modifier.pointerInput(index) { detectTapGestures { open() } } else Modifier)
                ) {
                    PulledCase(g, c.cover(g), c.state.physicalMedia[g.stableKey], side, Modifier.fillMaxSize())
                }
            }
            // Update 112: one keyed list (by game) for the one going back and the one coming out, so the game you leave keeps
            // its own picture on the way back — it used to be drawn afresh, flashing its plain cover for a moment.
            // (Update 228, #17: every game still going back, then the one coming out — drawn last, in front.)
            // (One keyed loop, as update 112 made it, so a game keeps its own picture from coming out to going back.)
            val focusKey = games.getOrNull(c.focus)?.stableKey
            val shown = buildList<ShelfBack?> {
                val seenKeys = HashSet<String>()
                for (b in backs) if (b.key != focusKey && b.key in indexOf && seenKeys.add(b.key)) add(b)
                pendingBack()?.let { pb -> if (seenKeys.add(pb.key)) add(pb) }
                if (c.game != null && focusKey != null) add(null)
            }
            // (Update 246, #60: picked before the loop — a `continue` in it gave each pass its own group, so the pulled
            // games weren't kept by their key.)
            val pulled = shown.mapNotNull { b ->
                val k = b?.key ?: focusKey ?: return@mapNotNull null
                val idx = if (b == null) c.focus else indexOf[k] ?: return@mapNotNull null
                Triple(b, k, idx)
            }
            for ((b, k, idx) in pulled) {
                key(k) {
                    // (842, D716: in its own scope - it reads the pull and the scroll every frame, and as an inner function it made the shelf again with it.)
                    OwnScope { Pulled(idx, if (b == null) ({ focusPull() }) else ({ b.a.value }), resting = b == null, vrow = if (b == null) focusVRow else backVRow(b)) }
                }
            }
        }

        // Footer: the game you're on and the count, like a shelf label.
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(footerH).nameStopsAtParts(), verticalArrangement = Arrangement_Center()) {
            c.game?.let { gg ->
                FullText(
                    LocalTitleOptions.current.display(gg.name), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, style = nameTextStyle(com.shelf.launcher.data.NameBackdrop.SHADOW)
                )
                FullText(
                    listOfNotNull(LocalTitleOptions.current.console(gg.platform), c.playtime(gg)?.let { stylePlaytime(it, c.lastPlayed(gg) != null) }, gamesCount(games.size)).joinToString("  ·  "),
                    color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, maxLines = 1
                )
            }
        }
    }
    }
}

/** Turned cases (update 103): how much of the spine's / the front's width still shows (cos 35° / cos 55°). */
private const val ANGLE_SPINE = 0.82f
private const val ANGLE_FRONT = 0.57f
private const val ANGLE_FRONT_DEG = 55f

/**
 * A case standing turned on the shelf: its spine on the left and its front, meeting at the corner nearest you, each
 * face going back from it (spine 35°, front 55°), like a box seen from its corner.
 */
@Composable
private fun AngledCase(g: Game, cover: String?, scans: List<Pair<String, String>>?, modifier: Modifier) {
    BoxWithConstraints(modifier) {
        val h = maxHeight
        val frontW = h * pulledAspect(g.platform, false)
        // What's left of the slot's width is the spine's share.
        val spineShown = (maxWidth - frontW * ANGLE_FRONT).coerceAtLeast(4.dp)
        val spineW = spineShown / ANGLE_SPINE
        Box(
            Modifier.offset(x = spineShown - spineW).size(spineW, h).graphicsLayer {
                transformOrigin = TransformOrigin(1f, 0.5f)
                rotationY = -35f
                cameraDistance = 10f * density
                flatTextFor3d() // Update 177: drawn flat, then turned (Android 13 text cache)
            }
        ) { GameSpine(g, scans, Modifier.fillMaxSize(), realFirst = true) }
        Box(
            Modifier.offset(x = spineShown).size(frontW, h).graphicsLayer {
                transformOrigin = TransformOrigin(0f, 0.5f)
                rotationY = ANGLE_FRONT_DEG
                cameraDistance = 10f * density
                flatTextFor3d() // Update 177: drawn flat, then turned (Android 13 text cache)
            }
        ) { PulledCase(g, cover, scans, false, Modifier.fillMaxSize(), detail = 240) }
    }
}

/**
 * Shelf 3D work (12 Nov): the pulled-out case as one rigid 3D case (Case3D), posed by [shelfCasePose]. True when it is the one
 * drawn (the caller draws nothing else for this game); false while it is still being made (drawn invisibly) or when this pull
 * keeps the flat path ([Shelf3D.decide]).
 */
@Composable
private fun ShelfPulled3D(
    c: StyleCtx, g: Game, p: Float, resting: Boolean,
    slotCx: androidx.compose.ui.unit.Dp, slotBottom: androidx.compose.ui.unit.Dp, slotW: androidx.compose.ui.unit.Dp, slotH: androidx.compose.ui.unit.Dp,
    bigCx: androidx.compose.ui.unit.Dp, bigTop: androidx.compose.ui.unit.Dp, bigH: androidx.compose.ui.unit.Dp, shape: Float,
    shapeKnown: Boolean = true, open: () -> Unit
): Boolean {
    val key = g.stableKey
    var ready by remember(key) { mutableStateOf(false) }
    var mode by remember(key) { mutableStateOf(Shelf3D.Mode.WAITING) }
    // (Hardware QA, 12 Nov: the spine Case3D made is not the game's own - a stand-in the shelf doesn't show: the shelf's path.)
    var foreignSpine by remember(key) { mutableStateOf(false) }
    val next = if (foreignSpine && mode == Shelf3D.Mode.WAITING) Shelf3D.Mode.FLAT else Shelf3D.decide(mode, ready && shapeKnown, shelfTurn3D(p))
    if (next != mode) androidx.compose.runtime.SideEffect { mode = next }
    val on = next == Shelf3D.Mode.CASE_3D
    androidx.compose.runtime.SideEffect { if (on) Shelf3D.active[key] = true else Shelf3D.active.remove(key) }
    androidx.compose.runtime.DisposableEffect(key) { onDispose { Shelf3D.active.remove(key); Shelf3D.drawnWhole.remove(key) } }
    // (Back on the shelf, or its turn not begun: drawn whole has to happen again on the next pull.)
    if (shelfTurn3D(p) <= 0f) Shelf3D.drawnWhole.remove(key)
    // (QA trace only: which path this pull took - shelf3d_qa.sh collects it with the recording.)
    if (QaTrace.on) androidx.compose.runtime.LaunchedEffect(key, next) { android.util.Log.e("VoltcapQA", "shelf3d $key ${next.name} ready=$ready") }
    // (QA trace only, hardware QA 12 Nov: every frame of a 3D pull - the pull, its turn, the decision, what shows - to find a jump
    // the Flip 2 recording showed: the case first seen ~40 degrees into its turn.)
    if (QaTrace.on) androidx.compose.runtime.SideEffect {
        android.util.Log.e("VoltcapQA", "shelf3dframe $key p=${"%.3f".format(p)} turn=${"%.3f".format(shelfTurn3D(p))} mode=${next.name} ready=$ready shape=$shapeKnown")
    }
    if (next == Shelf3D.Mode.FLAT) return false
    // (Its thickness: exactly the spine picture's as the shelf draws it - SpineSlot can draw it narrower than its slot.)
    val depth = (Shelf3D.drawnDepth[key] ?: (slotW / slotH)).coerceIn(0.03f, 0.4f)
    val d = androidx.compose.ui.platform.LocalDensity.current
    val pose = with(d) {
        shelfCasePose(p, slotCx.toPx(), slotBottom.toPx(), slotH.toPx(), bigCx.toPx(), bigTop.toPx(), bigH.toPx(), shape, depth, PULL_LIFT,
            ::shelfSlide, ::shelfTurn3D, ::shelfGrow)
    }
    // (Resting: the gentle bob as before - here a real turn of the case and a small rise.)
    val bob = if (resting && p >= 0.999f && Features.shelfBob.state.value) rememberShelfBob() else null
    val roomH = with(d) { pose.h.toDp() }
    val roomW = roomH * 2.2f
    val frontH = with(d) { pose.apparentH.toDp() }
    val original = Features.originalCases.state.value || Features.shelfPulled.state.value == Features.ShelfPulled.FRONT
    Box(
        Modifier
            .offset { IntOffset((pose.cx - roomW.toPx() / 2f).roundToInt(), (pose.cy - pose.h / 2f).roundToInt()) }
            .size(roomW, roomH)
            .graphicsLayer {
                // (Hand-over: drawn at ~1 level while the shelf's spine rises - its pictures ready on the GPU - then fading in
                // over the turn's start - Shelf3D.caseAlpha.)
                alpha = if (on) Shelf3D.caseAlpha(shelfTurn3D(p)) else 0f
                translationY = bob?.let { -size.height * 0.03f * (0.5f - 0.5f * kotlin.math.cos(it.first.value * 2f * Math.PI.toFloat())) } ?: 0f
            }
            // (Drawn whole at least once: from the next frame on the shelf's spine may go - Shelf3D.shelfSpineAlpha.)
            .drawWithContent { drawContent(); if (on && Shelf3D.blendIn(shelfTurn3D(p)) >= 1f) Shelf3D.drawnWhole.add(key) }
    ) {
        // The front's own place (the window flies out of it; the focus ring is round it), centred like the case.
        if (on) Box(Modifier.align(Alignment.Center).size(frontH * shape, frontH)
            .then(if (resting) Modifier.focusedCard() else Modifier).qaLitGame(resting, g) // (777b: the walk reads which game is pulled out)
            .then(if (resting) Modifier.pointerInput(key) { detectTapGestures { open() } } else Modifier))
        Case3D(
            g, c.cover(g), c.state.physicalMedia[key], pose.yaw, shape, Modifier.fillMaxSize(),
            pitch = pose.pitch, realFront = original, fill = 1f,
            yawOf = { pose.yaw + (bob?.let { 14f * kotlin.math.sin(it.second.value * 2f * Math.PI.toFloat()) } ?: 0f) },
            onReady = { ready = true }, depthOverride = depth,
            onSpineSource = { from -> if (from != "own") foreignSpine = true }
        )
    }
    return on
}

/** How far a pulled-out spine rises out of its gap, as a share of its height. */
private const val PULL_LIFT = 0.42f

/** 884: how far a case comes out while the key is held (0..1 of the pull: only its rise, before it turns). */
internal const val SHELF_HELD = 0.12f

private fun ease(t: Float): Float = FastOutSlowInEasing.transform(t.coerceIn(0f, 1f))

/**
 * Pull-out phases (0..1 of the whole move). Batch 523 (owner: "slide out, then a gentle turn; no flips" — before, the spine
 * turned away edge-on while a second picture came round from the other edge, both half-visible for a moment, and only then
 * grew: it read as a flip and a swap). Now ONE box: it slides up out of its gap (first 30 %), turns in place at the shelf's
 * size as a rigid box — the spine and the front side by side, each as wide as the turn shows it (30–70 %) — then the front,
 * now facing you, comes forward to its big place (62–100 %).
 */
private fun shelfSlide(p: Float): Float = ease(p / 0.3f)
internal fun shelfTurn(p: Float): Float = ease((p - 0.3f) / 0.4f)
/**
 * The 3D case's turn (owner, 12 Nov: "rotation begins while the case is already visibly moving ... reaches its full position
 * naturally"). The flat path's FastOutSlowIn over 30-70 % turned up to ~15 degrees in one 120 Hz frame on the Flip 2 - fine
 * for a flat card coming round edge-on, a snap for a rigid case. Here a symmetric smoothstep over 22-80 %: it starts while the
 * case is still rising and is at most ~3.6 % of the turn (~3 degrees) per 120 Hz frame of a 620 ms pull. Pure.
 */
internal fun shelfTurn3D(p: Float): Float {
    val x = ((p - TURN3D_FROM) / (TURN3D_TO - TURN3D_FROM)).coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}
internal const val TURN3D_FROM = 0.22f
internal const val TURN3D_TO = 0.80f
internal fun shelfGrow(p: Float): Float = ease((p - 0.62f) / 0.38f)
/** How far the neighbours had made room before Update 826 (kept for the motion tests: [shelfFrontFor]). */
private fun shelfFront(p: Float): Float = ease((p - 0.3f) / 0.7f)
/**
 * Sprint 525: how much room a game going back (at pull [p], 1 = out) still leaves the slot of the game coming out - a
 * smoothstep over the whole way back (at most ~1.5 x the average speed) instead of [shelfFront]'s fast middle third (~2.7 x
 * over 70 % of it), so that slot glides into its place instead of jumping. 0 at 0, 1 at 1. Pure.
 */
internal fun shelfClose(p: Float): Float { val x = p.coerceIn(0f, 1f); return x * x * (3f - 2f * x) }
/**
 * Update 826: the room the game going back (now at pull [p], [start] when it started) still takes from the spines past both games
 * while the game coming out (at pull [incoming]) opens its own: with that one's [shelfClose] it always adds up to one gap. Never
 * less than its own way back would leave, so a game taken back halfway starts where it was. Pure.
 */
internal fun shelfHandOver(p: Float, start: Float, incoming: Float): Float =
    maxOf(shelfClose(p), shelfClose(start) * (1f - shelfClose(incoming)))
/** Sprint 525: [shelfFront] for the motion tests. Pure. */
internal fun shelfFrontFor(p: Float): Float = shelfFront(p)
/** Which side of the front the spine is on as the box turns (-1: left, as a case's spine is). */
private const val SPINE_SIDE = -1f

/**
 * Batch 523: the turning box seen from the front, at angle [t] × 90° (0: spine facing you, 1: front facing you), spine [d] wide
 * and front [w] wide: each face's centre relative to the box's centre (spine, front) — they touch, nothing overlaps. Pure.
 */
internal fun shelfBoxFaces(t: Float, d: Float, w: Float): Pair<Float, Float> {
    val a = (t.coerceIn(0f, 1f) * Math.PI / 2).toFloat()
    val ds = d * kotlin.math.cos(a); val ws = w * kotlin.math.sin(a)
    val total = ds + ws
    // spine first (on SPINE_SIDE), then the front
    val spine = SPINE_SIDE * (total / 2f - ds / 2f)
    val front = -SPINE_SIDE * (total / 2f - ws / 2f)
    return spine to front
}

@Composable private fun ShelfTheme_accent(): Color = accentOnDark()

private fun Arrangement_Center() = androidx.compose.foundation.layout.Arrangement.Center

/** Width / height of the pulled-out game: its front (the console's cover frame) or its 3D box seen from the side. */
private fun pulledAspect(platform0: String, side: Boolean): Float {
    // (Update 228, #18: in the case picked for every game — R1 › Case — when there is one.)
    val platform = LookStyles.casePlatform(platform0) ?: platform0
    val box = MediaTemplates.of(platform)?.box
    if (side && box != null) return box.aspect * 1.12f
    val cov = MediaCovers.used(platform)
    return (cov?.frontAspect ?: 0.7f).coerceIn(0.55f, 1.45f)
}

/** Update 510: how long the bob takes to ease to rest when the home settles, and to swing back in on the first press. */
internal const val SHELF_BOB_SETTLE_MS = 900
internal const val SHELF_BOB_RESUME_MS = 600

/** The resting motion clocks (bob, turn), on their own beats. */
@Composable
private fun rememberShelfBob(): Pair<androidx.compose.runtime.State<Float>, androidx.compose.runtime.State<Float>> {
    val t = rememberInfiniteTransition(label = "shelfBob")
    val bob = t.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart), label = "bob")
    val turn = t.animateFloat(0f, 1f, infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart), label = "turn")
    return bob to turn
}

/** The pulled-out game: its front in the console's cover frame (or the plain cover), or the 3D box turned to its side. */
@Composable
private fun PulledCase(g: Game, cover: String?, scans: List<Pair<String, String>>?, side: Boolean, modifier: Modifier, detail: Int = 480) =
    // Update 151: the shelf waits for the case (a plain case shape meanwhile), never the cover first (waitForCase).
    PulledOutCase(g, cover, scans, side, modifier, detail, waitForCase = true)

/** 919 (D969): how long the pulled-out case stands plain while the game's scans are still being looked up. */
internal const val SCAN_WAIT_MS = 1200L

/**
 * The game pulled out of a shelf of spines (Game shelf, TV room shelf; update 129: shared), as set in "Pulled out, it
 * shows" ([Features.shelfPulled]):
 * - Real case (default): its own scanned case when ScreenScraper has one, else Voltcap's (the console's cover frame);
 * - Voltcap's case: always the console's cover frame with the cover in it;
 * - Plain cover: the cover alone;
 * - 3D box from the side ([side]).
 */
@Composable
internal fun PulledOutCase(
    g: Game, cover: String?, physical: List<Pair<String, String>>?, side: Boolean, modifier: Modifier, detail: Int = 480,
    /**
     * Update 151 (Game shelf): the real case from the first frame. While the game's scans aren't known yet ([physical]
     * null: not looked up, which the shelf does at once) a plain case in the case's shape stands in, and the scan comes
     * in over that plain case, not over the cover. (Moving along the shelf showed the cover, or a wide picture, first
     * and only then the real case.)
     */
    waitForCase: Boolean = false,
    /**
     * Shelf flash work (12 Nov): called once what this draws is complete - the scan drawn, else at once (the plain case, the
     * cover case, the 3D box draw their own stand-ins as the shelf does). The window's flying case waits for it.
     */
    onArtReady: (() -> Unit)? = null
) {
    val mode = Features.shelfPulled.state.value
    // Update 228 (#18): R1 › Case (one console's case for every game) did nothing here — the shelf drew each game in its
    // own console's case, and its own scan. Now as every other case view (RealMedia.kt): the picked case, with the
    // game's cover in it and never its own scan, the case's own branding left off (LocalCaseOwner).
    val cp = LookStyles.casePlatform(g.platform) ?: g.platform
    val forAll = LookStyles.caseForAll() && cp != g.platform
    val phys = if (forAll) emptyList() else physical
    val box = MediaTemplates.of(cp)?.box
    // The game's own scanned case and spine (update 101). Update 129: "Real case" always looks for the scan first.
    val original = Features.originalCases.state.value || mode == Features.ShelfPulled.FRONT
    val scan = if (original) BoxTexture.front(phys, g.platform) else phys?.firstOrNull { it.first == "Box" }?.second
    val ownSpine = if (original) BoxTexture.spine(phys, g.platform) else null
    // Update 151: not known yet → the plain case shape (only where a scan would win over the cover).
    // (819: nor for an Android app - it never has a scan, and its case stood blank until the look-up came back)
    // (919, D969: no longer than a moment. With slow or no internet the look-up takes many seconds, and the game you are on stood as an
    // empty dark box all that time; then its case with its cover shows, and a scan that is found after all fades in over that.)
    var waitedLong by androidx.compose.runtime.remember(g.stableKey) { androidx.compose.runtime.mutableStateOf(false) }
    if (waitForCase) androidx.compose.runtime.LaunchedEffect(g.stableKey, phys == null) { if (phys == null) { kotlinx.coroutines.delay(SCAN_WAIT_MS); waitedLong = true } }
    val waiting = waitForCase && !waitedLong && phys == null && !androidOwnCase(g.platform) && ((side && box != null) || mode == Features.ShelfPulled.FRONT)
    // (Everything but the scan is complete as drawn: the plain case while scans are looked up is the shelf's own too.)
    val scanPath = !waiting && !(side && box != null) && mode == Features.ShelfPulled.FRONT && scan != null && !androidOwnCase(g.platform)
    if (onArtReady != null && !scanPath) androidx.compose.runtime.LaunchedEffect(Unit) { onArtReady() }
    if (waiting) {
        val aspect = if (side && box != null) box.aspect * 1.12f
            else MediaCovers.used(cp)?.frontAspect ?: realCaseMm(cp)?.let { it.first / it.second } ?: 0.7f
        BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
            val w = minOf(maxWidth, maxHeight * aspect)
            Box(Modifier.size(w, w / aspect).clip(RoundedCornerShape(3.dp)).background(CaseArtPlaceholder).border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(3.dp)))
        }
        return
    }
    if (side && box != null) {
        val (front, isBox) = if (original && scan != null) scan to true else boxFront(box, cover, scan)
        Box3D(box, front, isBox, gameDisplayName(g.name), modifier, spin = false, detail = detail, realSpine = ownSpine, game = g)
        return
    }
    val cov = if (mode != Features.ShelfPulled.COVER) MediaCovers.used(cp) else null
    var scanFailed by androidx.compose.runtime.remember(scan) { androidx.compose.runtime.mutableStateOf(false) }
    // (Update 202: never for an Android game — its case is Voltcap's own with the Android band, androidOwnCase.)
    if (mode == Features.ShelfPulled.FRONT && scan != null && !scanFailed && !androidOwnCase(g.platform)) {
        // (Update 151: on the shelf the scan fades in over the plain case, not over the cover.)
        ScanCase(scan, cov?.frontAspect ?: realCaseMm(cp)?.let { it.first / it.second } ?: 0.7f, modifier, onFail = { scanFailed = true }, cover = if (waitForCase && !waitedLong) null else cover,
            onShown = onArtReady)
        return
    }
    // (Update 173: an app without art: its icon in the case's window.)
    if (cov != null) androidx.compose.runtime.CompositionLocalProvider(LocalCaseOwner provides if (forAll) g.platform else null) {
        Box(modifier, contentAlignment = Alignment.Center) {
            CoverCase(cov, coverOrAppIcon(g, rememberWrapFront(cover, g.platform, decode = false)), caseGround(g), Modifier.fillMaxSize(), hidden = wrapShapePending(cover, g.platform))
            // (829: no cover - the game's name in the case's window, as Case stacks and Coverflow show it; the window stood empty)
            if (cover == null && g.appPackage == null) BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                val w = minOf(maxWidth, maxHeight * cov.frontAspect); val h = w / cov.frontAspect
                Box(Modifier.size(w, h)) {
                    Box(Modifier.offset(w * cov.win[0], h * cov.win[1]).size(w * (cov.win[2] - cov.win[0]), h * (cov.win[3] - cov.win[1]))) {
                        if (Features.caseConsoleFront.state.value) NoArtCover(g, gameDisplayName(g.name), lane = null, badge = false, plate = false) else StyleNamePlate(gameDisplayName(g.name), lane = null)
                    }
                }
            }
        }
    }
    else Box(modifier.clip(RoundedCornerShape(4.dp)).background(placeholderBrush(g.hue))) {
        // (Update 202: the cover's file's flat strips trimmed — coverModel / TrimMargins.kt; Crop fills the front.)
        // (Batch 520: CropUnlessMuchCut as every case view — a wide picture you picked is shown whole, not its middle.)
        if (cover != null) AsyncImage(coverModel(cover), g.name, contentScale = CropUnlessMuchCut, modifier = Modifier.fillMaxSize().pixelArtwork())
        else if (ArtFallback.automatic()) { if (g.appPackage != null) AppIconArt(g.appPackage, wide = false, modifier = Modifier.fillMaxSize()) else NoArtCover(g, gameDisplayName(g.name), lane = null) }
    }
}

/**
 * 954: how the shelf moves right now - how far slot i on shelf r is out, and the room it makes -, read by the spines only while
 * they are placed and drawn ([StandingCase]), never while composing.
 */
@androidx.compose.runtime.Stable
private class ShelfMoves {
    var out by mutableStateOf<(Int, Int) -> Float>({ _, _ -> 0f })
    var room by mutableStateOf<(Int, Int) -> Dp>({ _, _ -> 0.dp })
    fun pulled(i: Int, r: Int): Float = out(i, r)
    fun slotRoom(i: Int, r: Int): Dp = room(i, r)
}

/** One game standing on its shelf: its spine, its front or the turned case. It is given its own pictures only, so a step (or another game's art coming in) leaves it alone. */
@Composable
private fun StandingCase(g: Game, cover: String?, scans: List<Pair<String, String>>?, i: Int, r: Int, s: ShelfSlot, stand: Features.ShelfStand, plan: ShelfPlan, rowLeft: Dp, lift: Dp, areaW: Dp, moves: ShelfMoves, tap: (Int) -> Unit) {
    androidx.compose.runtime.SideEffect { if (QaTrace.on) QaTrace.count("StandingCase"); TestHooks.standingMade++ }
    // Update 501: a standing spine shows the top of its case — the plastic running back toward the
    // middle of the view, lit at the front edge (drawCaseTop, as on Cover details' shelf). Drawn inside the
    // spine's own kept layer (made [cap] taller), so it moves and turns with the spine and costs nothing
    // per frame; the spine's place, size and picture are unchanged. Off with Spine depth Off.
    val cap = if (stand == Features.ShelfStand.SPINES) shelfCapHeight(s.h, plan.rowH) else 0.dp
    val vanish = areaW / 2 - (rowLeft + s.x)
    Box(
        Modifier
            .offset { IntOffset((rowLeft + s.x).roundToPx(), (lift + plan.rowH * 0.9f - s.h - cap).roundToPx()) }
            .size(s.w, s.h + cap)
            // Pulled out: it slides up out of its place; a spine then turns away as the front comes round,
            // a front / turned case hands over to the pulled-out one as that comes forward.
            .graphicsLayer {
                val pv = moves.pulled(i, r)
                translationX = moves.slotRoom(i, r).toPx()
                // (Update 501: turned round the spine's own middle, not the taller layer's.)
                if (cap > 0.dp) transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, (cap.toPx() + s.h.toPx() / 2f) / size.height)
                if (pv > 0f) {
                    translationY = -s.h.toPx() * PULL_LIFT * shelfSlide(pv)
                    if (stand == Features.ShelfStand.SPINES) {
                        // (Batch 523: the box's spine face — turning with the front, beside it, never over it.)
                        // (With the 3D case on, the 3D case's own turn - the two coincide through the hand-over.)
                        val t = if (Shelf3D.on(g.stableKey)) shelfTurn3D(pv) else shelfTurn(pv)
                        rotationY = -SPINE_SIDE * 90f * t
                        cameraDistance = 14f * density
                        val frontW = s.h.toPx() * pulledAspect(g.platform, Features.shelfPulled.state.value == Features.ShelfPulled.SIDE)
                        translationX += shelfBoxFaces(t, s.w.toPx(), frontW).first
                        // (Shelf 3D work: while the 3D case has it, this spine - its picture, top and shading -
                        // stays whole under the 3D case fading in on top, and goes once that is whole:
                        // Shelf3D.shelfSpineAlpha / blendIn. Two half-faded layers let the dark show through.)
                        alpha = if (t >= 0.999f) 0f else if (Shelf3D.on(g.stableKey)) Shelf3D.shelfSpineAlpha(t, g.stableKey in Shelf3D.drawnWhole) else 1f
                        // (QA trace only, hardware QA 12 Nov: this spine's own frames of a pull, beside shelf3dframe.)
                        if (QaTrace.on && Shelf3D.enabled && pv < 1f) android.util.Log.e("VoltcapQA", "shelfspineframe ${g.stableKey} pv=${"%.3f".format(pv)} t=${"%.3f".format(t)} alpha=${"%.2f".format(alpha)} on=${Shelf3D.on(g.stableKey)}")
                    } else {
                        alpha = if (shelfTurn(pv) > 0f) 0f else 1f
                    }
                }
                // (0.6.15: every spine in its own kept layer — a bookcase of ~150 spines was drawn piece by
                // piece (strip, corners, picture) on every frame of a move; now each is one picture.)
                compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
            }
            .pointerInput(i) { detectTapGestures { tap(i) } }
    ) {
        when (stand) {
            Features.ShelfStand.SPINES -> Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(s.h)) {
                // (The top is drawn on the spine picture itself — SpineSlot — which can be narrower than its slot.)
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalCaseTopVanish provides CaseTop(with(androidx.compose.ui.platform.LocalDensity.current) { vanish.toPx() }, cardboardBoxConsole(g.platform)),
                    // (Shelf 3D work: the drawn spine's width / height, for the 3D case's thickness.)
                    LocalSpineDrawn provides (if (Shelf3D.enabled) ({ r: Float -> Shelf3D.drawnDepth[g.stableKey] = r }) else null)
                ) {
                    // (Update 348, Toni: "on the shelf the games should always use real spines if possible": here a game's real spine wins
                    // even over one spine picked for every game or Matching spines — those still dress the games without one.)
                    GameSpine(g, scans, Modifier.fillMaxSize(), realFirst = true)
                }
            }
            Features.ShelfStand.FRONTS -> PulledCase(g, cover, scans, false, Modifier.fillMaxSize(), detail = 240)
            Features.ShelfStand.ANGLED -> AngledCase(g, cover, scans, Modifier.fillMaxSize())
        }
    }
}

/**
 * A game as its spine (the bookcase, and update 113's Spines game look everywhere): [physical] is its scans (null:
 * the ones the home screen has, [HomeScans]).
 */
@Composable
internal fun GameSpine(g: Game, physical: List<Pair<String, String>>?, modifier: Modifier, fit: Boolean = false, realFirst: Boolean = false, onTone: ((Int) -> Unit)? = null,
    /** 821 (D531): with [fit], on the spine itself (the focus frame hugs it, not the wider place). */
    body: Modifier = Modifier) {
    androidx.compose.runtime.SideEffect { if (QaTrace.on) QaTrace.count("Spine") } // (Update 492, D137: rebuilds per move)
    // [fit]: kept at a spine's shape in the middle of a box of another shape (a cover-shaped slot).
    // [realFirst] (Update 348, Game shelf): the game's real spine wins over a spine picked for all / Matching spines.
    if (fit) {
        Box(modifier, contentAlignment = Alignment.Center) {
            SpineBody(g, physical, Modifier.fillMaxHeight().aspectRatio(SPINE_ASPECT, matchHeightConstraintsFirst = true).then(body), realFirst, onTone)
        }
    } else SpineBody(g, physical, modifier, realFirst, onTone)
}

@Composable
private fun SpineBody(g: Game, physical: List<Pair<String, String>>?, modifier: Modifier, realFirst: Boolean = false, onTone: ((Int) -> Unit)? = null) {
    val scans = physical ?: HomeScans.map[g.stableKey]
    // Not looked up yet (the Spines look on a layout that doesn't ask for scans): ask once it has stayed on screen a moment.
    // (Update 122: always — a game's real spine is used whatever the Original cases switch says.)
    if (physical == null && !HomeScans.map.containsKey(g.stableKey)) {
        LaunchedEffect(g.stableKey) { kotlinx.coroutines.delay(400); HomeScans.need?.invoke(g) }
    }
    // The game's own spine (update 92 / 101): ScreenScraper's spine scan, turned upright when it was scanned lying down
    // (update 123: a strip cut from its box scan only with "Spines cut from box scans" on). Else the console's spine below.
    // Update 122: a real spine scan always wins over Voltcap's own spines (the console's template spine with the name,
    // the strip of the cover): it used to need Original cases on, so games with their real spine still showed ours.
    // (Update 129: none of the games' own spines while one console's spine is picked for all, R1 › Spine.)
    val forAll0 = LookStyles.spineForAll()
    // (Update 147: "Matching spines" leaves the real scans out, so every spine is Voltcap's own.)
    val matching0 = Features.spinesOwn.state.value
    // (Update 348: on the Game shelf a real spine always comes first — [realFirst]; the picks still dress the rest below.)
    val forAll = forAll0 && !realFirst
    val matching = matching0 && !realFirst
    // Update 205: its scans aren't known yet (they're all read at start; this is the first moment): a neutral strip in
    // the game's colour, never Voltcap's own spine that then pops to the real one.
    if (physical == null && g.sourceType == com.shelf.launcher.data.SourceType.ROM && !HomeScans.known(g.stableKey) && !forAll && !matching) {
        Box(modifier.clip(RoundedCornerShape(2.dp)).background(placeholderBrush(g.hue)))
        return
    }
    // (Update 317: your own cut of the full case scan first — BoxTexture.userSpine.)
    val realSpine = if (forAll || matching) null else BoxTexture.userSpine(scans, g.platform) ?: scans?.firstOrNull { it.first == "Spine" }?.second
    val own = realSpine ?: if (Features.originalCases.state.value && !forAll && !matching) BoxTexture.spine(scans, g.platform) else null
    var failed by androidx.compose.runtime.remember(own) { androidx.compose.runtime.mutableStateOf(false) }
    // (Sprint 525, the original Shelf's spine flicker - QA trace only: which picture this spine shows and how it changed,
    // per game: EMPTY / SWAP / REDECODE as for the 3D cases' spines, and a spine composed again from nothing - ENTER.)
    if (QaTrace.on) OldSpineTrace.Track(g.stableKey, when {
        own != null && !failed -> if (own == realSpine && realSpine == BoxTexture.userSpine(scans, g.platform)) "custom" else "real"
        else -> "own-or-strip"
    }, own)
    if (own != null && !failed) {
        // Update 147: the scan's own shape (width / height standing up), so a slot wider than the spine no longer
        // stretches it sideways; until it has loaded, the usual spine shape.
        // (Sprint 525: what this picture measured the last time it loaded - SpineGeom - so a spine composed again (a shelf
        // coming back into view, a category, the layout reopened) stands at its own width and the right way up from its
        // first frame, instead of a frame at the usual width and lying the wrong way while its picture comes back.)
        var lying by androidx.compose.runtime.remember(own) { androidx.compose.runtime.mutableStateOf(SpineGeom.lying(own) ?: false) }
        var shape by androidx.compose.runtime.remember(own) { androidx.compose.runtime.mutableFloatStateOf(SpineGeom.shape(own) ?: SPINE_ASPECT) }
        SpineSlot(shape, modifier, g.stableKey.hashCode()) { inner ->
            Box(inner.clip(RoundedCornerShape(2.dp)).background(placeholderBrush(g.hue))) {
                // (Update 410, D97: [onTone] reports the scan's own colour — the Cardboard box paints a case's body in it — so the
                // image is decoded in software only for that caller.)
                val ctx = androidx.compose.ui.platform.LocalContext.current
                AsyncImage(
                    if (onTone == null) own else coil.request.ImageRequest.Builder(ctx).data(own).allowHardware(false).build(),
                    g.name, contentScale = ContentScale.FillBounds,
                    onSuccess = { s ->
                        val d = s.result.drawable
                        if (onTone != null) (d as? android.graphics.drawable.BitmapDrawable)?.bitmap?.let { b -> runCatching {
                            onTone(averageColor(android.graphics.Bitmap.createScaledBitmap(b, 12, 24, true)))
                        } }
                        lying = d.intrinsicWidth > d.intrinsicHeight
                        if (d.intrinsicWidth > 0 && d.intrinsicHeight > 0) {
                            val a = if (lying) d.intrinsicHeight.toFloat() / d.intrinsicWidth else d.intrinsicWidth.toFloat() / d.intrinsicHeight
                            shape = a.coerceIn(0.03f, 0.35f)
                            SpineGeom.put(own, shape, lying)
                            RealSpineShape.note(g.platform, shape, own)
                        }
                    },
                    onError = { failed = true; if (QaTrace.on) android.util.Log.e("VoltcapQA", "oldspine ${g.stableKey} ERROR") },
                    modifier = if (lying) Modifier.spineText().fillMaxSize() else Modifier.fillMaxSize()
                )
            }
        }
        return
    }
    // Update 125: no real spine: your own console spine (CustomSpines; Steam's and Android's too), the name fitted in the
    // box left for it.
    val tpl = if (Features.coverTemplates.state.value || forAll0 || matching0 || MediaCovers.own(g.platform) != null) CustomSpines.of(LookStyles.spinePlatform(g.platform)) else null
    val name = gameDisplayName(g.name)
    if (tpl != null && OwnSpines.isOwn(tpl.res)) {
        // (Update 305: Voltcap's own Steam / Android spine drawn for this game — its title, its cover's accent — as the 3D
        // cases show it.)
        SpineSlot(tpl.aspect, modifier, g.stableKey.hashCode()) { inner ->
            OwnSpine(tpl.res, name, HomeScans.cover?.invoke(g.stableKey), inner.clip(RoundedCornerShape(2.dp)))
        }
        return
    }
    // 879: laid out like the console's real ones, for the slot it stands in.
    if (caseSideFor(g)) {
        // (881, Flip 2: with odd, very slim scans beside it the side was a thin strip with tiny letters: near its own shape at least.)
        SpineSlot(caseSideAspect(g).let { own -> RealSpineShape.of(g.platform)?.coerceIn(own * 0.8f, own * 1.25f) ?: own }, modifier, g.stableKey.hashCode()) { inner ->
            Box(inner) { SidePicture(g, name) }
        }
        return
    }
    if (tpl != null) {
        // (Update 147: at the console spine's own shape, not stretched to a wider slot.)
        // (Update 338, Toni: "PS1 custom spines are way wider than the normal ones" — as slim as the console's real spines
        // on the shelf beside it, once a few of those have loaded.)
        SpineSlot(RealSpineShape.of(g.platform) ?: tpl.aspect, modifier, g.stableKey.hashCode()) { inner ->
            SpinePicture(tpl, inner.clip(RoundedCornerShape(2.dp))) { ink ->
                Box(Modifier.fillMaxSize().padding(horizontal = 1.dp, vertical = 2.dp), contentAlignment = Alignment.Center) {
                    SpineName(name, ink, Modifier.spineText())
                }
            }
        }
        return
    }
    // Update 119: no real spine (no scan of its own, none for its console in the pack): no drawn stand-in any more —
    // a strip of the game's own cover, with its name up it, until a real spine is there.
    val cover = HomeScans.cover?.invoke(g.stableKey)
    Box(modifier.clip(RoundedCornerShape(2.dp)).background(caseGround(g)).spineDepth(g.stableKey.hashCode())) {
        if (cover != null) AsyncImage(cover, g.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.45f)))),
            contentAlignment = Alignment.Center
        ) {
            SpineName(name, Color.White, Modifier.spineText())
        }
    }
}

/** 879's side of [g]'s case, filling its place. (881: on its own, so a spine gliding along the shelf doesn't work it out again on every frame.) */
@Composable
private fun SidePicture(g: Game, name: String) {
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize().clip(RoundedCornerShape(2.dp))) {
        val slot = if (maxHeight > 0.dp && maxHeight != androidx.compose.ui.unit.Dp.Infinity) maxWidth / maxHeight else caseSideAspect(g)
        val side = rememberCaseSide(g, name, kotlin.math.round(slot * 100f) / 100f, true)
        val pic = remember(side.bitmap) { side.bitmap?.asImageBitmap() }
        if (pic != null) androidx.compose.foundation.Image(pic, g.name, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
        else Box(Modifier.fillMaxSize().background(placeholderBrush(g.hue)))
    }
}

/**
 * Update 147: a spine of shape [aspect] (width / height) in [modifier]'s slot: the slot's full height, as wide as that
 * shape makes it (never wider than the slot), in the middle — a wider slot no longer stretches the picture.
 */
@Composable
private fun SpineSlot(aspect: Float, modifier: Modifier, seed: Int, content: @Composable (Modifier) -> Unit) {
    androidx.compose.foundation.layout.BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        // (Update 393: a scan close to the slot's shape fills it, so neighbours touch; a very different one keeps its own shape.)
        val w = if (maxHeight == androidx.compose.ui.unit.Dp.Infinity || maxWidth == androidx.compose.ui.unit.Dp.Infinity || maxHeight <= 0.dp) maxWidth
            else maxHeight * CaseThickness.spineFill(maxWidth / maxHeight, aspect)
        // (Update 501: on the Game shelf, the top of the case above the picture — LocalCaseTopVanish, the view's middle from
        // the slot's left edge; moved to the picture's own left edge here.)
        val caseTop = LocalCaseTopVanish.current
        val top = if (caseTop == null) Modifier else {
            val inset = with(androidx.compose.ui.platform.LocalDensity.current) { ((maxWidth - w) / 2).toPx() }
            Modifier.drawBehind { drawCaseTop(Features.spineDepth.state.value, caseTop.vanish - inset, caseTop.cardboard) }
        }
        LocalSpineDrawn.current?.let { report -> if (maxHeight > 0.dp && maxHeight != androidx.compose.ui.unit.Dp.Infinity) { val r = w / maxHeight; androidx.compose.runtime.SideEffect { report(r) } } }
        content(Modifier.width(w).fillMaxHeight().then(top).spineDepth(seed))
    }
}

/** Update 501: set by the Game shelf round a standing spine — where the view's middle is, in px from the spine slot's left edge. */
internal val LocalCaseTopVanish = androidx.compose.runtime.compositionLocalOf<CaseTop?> { null }

/** Update 501: [vanish] in px from the slot's left edge; [cardboard]: the console's games came in cardboard boxes.
 *  (881: a data class - an equal one made again with the shelf no longer rebuilds every spine on it.) */
internal data class CaseTop(val vanish: Float, val cardboard: Boolean)

/**
 * Update 124: a game's name up its spine — as big as fits (11 sp down to 6 sp), over two lines when it has to, so long
 * names no longer end in "…" after a few letters.
 */
@Composable
internal fun SpineName(name: String, ink: Color, modifier: Modifier, shadow: androidx.compose.ui.graphics.Shadow? = null) {
    // (Update 376: on a spine too slim for two readable lines (PS1 / GBA width) the name runs as ONE line, so it is not
    // cut by the neighbouring line; a longer name slides, as FullText does.)
    // (Update 391: NO sliding on a spine — the name is measured in the strip it gets (length x thickness) and fitted: the
    // size steps down from 11 sp to 3.5 sp and as soon as another line fits across the spine the name wraps onto it, a
    // word wider than the strip is broken where it must be. Stable: the same name always gets the same size and lines.)
    androidx.compose.foundation.layout.BoxWithConstraints {
        val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 8)
        val density = androidx.compose.ui.platform.LocalDensity.current
        val along = constraints.maxHeight
        val across = constraints.maxWidth
        // (Update 505, rule 11 — Case Stacks / Game shelf template spines showed "The Legend Of Zelda A Link To The" and "Super
        // Mario World 2 Yoshi's": the name was measured in a bare TextStyle but drawn in the screen's text style, whose letter
        // spacing made it wider, so its last word wrapped onto a line the spine had no room for. Measured and drawn in the
        // same style now.)
        val base = androidx.compose.material3.LocalTextStyle.current.let { if (shadow != null) it.copy(shadow = shadow) else it }
        val fit = remember(name, along, across, density, base) {
            var s = 11f
            var rows = 1
            if (along > 0 && along != Constraints.Infinity && across > 0 && across != Constraints.Infinity) {
                while (true) {
                    rows = (across / (s * 1.05f * density.fontScale * density.density)).toInt().coerceAtLeast(1)
                    val r = measurer.measure(
                        name, spineNameStyle(base, s),
                        overflow = TextOverflow.Clip, maxLines = rows, constraints = Constraints(maxWidth = along, maxHeight = across)
                    )
                    if (!r.hasVisualOverflow || s <= 3.5f) break
                    s = maxOf(3.5f, s - 0.5f)
                }
            }
            s to rows
        }
        Text(
            name, color = ink, maxLines = fit.second, overflow = TextOverflow.Clip,
            style = spineNameStyle(base, fit.first),
            modifier = modifier
        )
    }
}

/** Lays text out turned on its side (reads top to bottom), as printed on a spine. */
private fun Modifier.spineText(): Modifier = this
    .layout { measurable, constraints ->
        val p = measurable.measure(Constraints(maxWidth = constraints.maxHeight.takeIf { it != Constraints.Infinity } ?: 2000, maxHeight = constraints.maxWidth))
        layout(p.height, p.width) { p.placeWithLayer(-(p.width - p.height) / 2, (p.width - p.height) / 2) { rotationZ = 90f } }
    }

private class ShelfPalette(
    val wallTop: Color, val wallBottom: Color,
    val topFace: List<Color>, val front: List<Color>, val edge: Color, val shine: Color,
    val upright: List<Color>, val grain: Color
)

private fun shelfPalette(look: Features.ShelfLook): ShelfPalette = when (look) {
    Features.ShelfLook.WOOD -> ShelfPalette(
        Color(0x00000000), Color(0x66291A0F),
        listOf(Color(0xFFB98757), Color(0xFF9C6D43)), listOf(Color(0xFF7A5232), Color(0xFF54351F), Color(0xFF3A2516)),
        Color(0xFF24150B), Color(0x55FFE2BE),
        listOf(Color(0xFF5A3A22), Color(0xFF7A5232), Color(0xFF4A2F1B)), Color(0x22000000)
    )
    Features.ShelfLook.GLASS -> ShelfPalette(
        Color(0x00FFFFFF), Color(0x26FFFFFF),
        listOf(Color(0xCCFFFFFF), Color(0x88E7F0F8)), listOf(Color(0x77D8E6F2), Color(0x44B9CCDD), Color(0x22FFFFFF)),
        Color(0x66FFFFFF), Color(0xAAFFFFFF),
        listOf(Color(0x44FFFFFF), Color(0x22FFFFFF), Color(0x44FFFFFF)), Color(0x10FFFFFF)
    )
    Features.ShelfLook.DARK -> ShelfPalette(
        Color(0x00000000), Color(0x77000000),
        listOf(Color(0xFF50545F), Color(0xFF3C3F49)), listOf(Color(0xFF2E3039), Color(0xFF1F2128), Color(0xFF121317)),
        Color(0xFF08090B), Color(0x44FFFFFF),
        listOf(Color(0xFF1A1B21), Color(0xFF2A2C35), Color(0xFF15161B)), Color(0x14FFFFFF)
    )
}

/** Update 499: how dark the games' contact shadow on a shelf's top face starts (lighter on glass). */
/**
 * Update 501: room above a standing spine for the top of its case (drawCaseTop draws up to 8.5 % of the spine's height),
 * kept under the shelf above: never more than 5.5 % of the shelf's height (the spines' tops stand 6 % below it).
 */
internal fun shelfCapHeight(spineH: Dp, rowH: Dp): Dp = minOf(spineH * 0.085f, rowH * 0.055f)

/** Update 501: the pulled-out case's shadow on the board — none while it is still in its slot, lighter on glass. */
internal fun pulledShadowAlpha(turn: Float, look: Features.ShelfLook): Float =
    turn.coerceIn(0f, 1f) * (if (look == Features.ShelfLook.GLASS) 0.28f else 0.5f)

internal fun shelfContactAlpha(look: Features.ShelfLook): Float = if (look == Features.ShelfLook.GLASS) 0.16f else 0.34f

/**
 * One shelf of the bookcase: the back of the row (darker toward the board, so the games sit in a recess) and a board
 * with a lit top face, a front edge that catches the light, and a shadow thrown on the games' feet and on the wall below.
 */
@Composable
private fun ShelfBoard(look: Features.ShelfLook, modifier: Modifier) {
    val pal = remember(look) { shelfPalette(look) }
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width
        val h = size.height
        val boardH = h * 0.1f
        val boardTop = h - boardH
        val topFaceH = boardH * 0.38f
        // The recess behind the games: light at the top, darker where they stand.
        drawRect(Brush.verticalGradient(listOf(pal.wallTop, pal.wallBottom), startY = 0f, endY = boardTop), size = androidx.compose.ui.geometry.Size(w, boardTop))
        // A soft shadow from the board above, along the top of the recess.
        drawRect(
            Brush.verticalGradient(listOf(Color.Black.copy(alpha = if (look == Features.ShelfLook.GLASS) 0.10f else 0.28f), Color.Transparent), startY = 0f, endY = h * 0.07f),
            size = androidx.compose.ui.geometry.Size(w, h * 0.07f)
        )
        // The board's top face (what the games stand on) …
        drawRect(
            Brush.verticalGradient(pal.topFace, startY = boardTop, endY = boardTop + topFaceH),
            topLeft = androidx.compose.ui.geometry.Offset(0f, boardTop), size = androidx.compose.ui.geometry.Size(w, topFaceH)
        )
        // (Update 499, Batch C: a soft contact shadow where the games stand — the spines sat on the lit top face with no
        // shadow at their feet, so the row read as flat strips stuck to the board. One gradient per shelf, in the kept layer.)
        drawRect(
            Brush.verticalGradient(listOf(Color.Black.copy(alpha = shelfContactAlpha(look)), Color.Transparent), startY = boardTop, endY = boardTop + topFaceH * 0.75f),
            topLeft = androidx.compose.ui.geometry.Offset(0f, boardTop), size = androidx.compose.ui.geometry.Size(w, topFaceH * 0.75f)
        )
        // … its front …
        drawRect(
            Brush.verticalGradient(pal.front, startY = boardTop + topFaceH, endY = h),
            topLeft = androidx.compose.ui.geometry.Offset(0f, boardTop + topFaceH), size = androidx.compose.ui.geometry.Size(w, boardH - topFaceH)
        )
        // … the light on its front edge and the dark line under it.
        drawLine(pal.shine, androidx.compose.ui.geometry.Offset(0f, boardTop + topFaceH), androidx.compose.ui.geometry.Offset(w, boardTop + topFaceH), strokeWidth = 1.5f)
        drawLine(pal.edge, androidx.compose.ui.geometry.Offset(0f, h - 1f), androidx.compose.ui.geometry.Offset(w, h - 1f), strokeWidth = 2f)
        // Wood grain / brushed lines along the board.
        if (look != Features.ShelfLook.GLASS) {
            var y = boardTop + topFaceH + (boardH - topFaceH) * 0.3f
            while (y < h - 2f) {
                drawLine(pal.grain, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(w, y), strokeWidth = 1f)
                y += (boardH - topFaceH) * 0.34f
            }
        }
        // The shadow the board throws on whatever is under it.
        drawRect(
            Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.38f), Color.Transparent), startY = h, endY = h + 9.dp.toPx()),
            topLeft = androidx.compose.ui.geometry.Offset(0f, h), size = androidx.compose.ui.geometry.Size(w, 9.dp.toPx())
        )
    }
}

/**
 * The whole screen as the bookcase the shelves are in (Game shelf › Bookcase background): a back panel with faint
 * planks, the two side uprights where the shelves end, and a top crown above the first shelf.
 */
@Composable
internal fun ShelfBackdrop(look: Features.ShelfLook, modifier: Modifier) {
    val pal = remember(look) { shelfPalette(look) }
    val back = when (look) {
        Features.ShelfLook.WOOD -> listOf(Color(0xFF3B2718), Color(0xFF2A1A10))
        Features.ShelfLook.GLASS -> listOf(Color(0x14FFFFFF), Color(0x08FFFFFF))
        Features.ShelfLook.DARK -> listOf(Color(0xFF16171C), Color(0xFF0D0E11))
    }
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width
        val h = size.height
        val post = 18.dp.toPx()
        drawRect(Brush.verticalGradient(back))
        // Faint vertical planks on the back panel.
        var x = post
        val plank = (w - post * 2) / 9f
        while (x < w - post) {
            drawLine(pal.grain, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, h), strokeWidth = 1f)
            x += plank
        }
        // Side uprights, lit from the left.
        drawRect(Brush.horizontalGradient(pal.upright, startX = 0f, endX = post), size = androidx.compose.ui.geometry.Size(post, h))
        drawRect(Brush.horizontalGradient(pal.upright.reversed(), startX = w - post, endX = w), topLeft = androidx.compose.ui.geometry.Offset(w - post, 0f), size = androidx.compose.ui.geometry.Size(post, h))
        drawLine(pal.shine, androidx.compose.ui.geometry.Offset(post, 0f), androidx.compose.ui.geometry.Offset(post, h), strokeWidth = 1f)
        drawLine(pal.edge, androidx.compose.ui.geometry.Offset(w - post, 0f), androidx.compose.ui.geometry.Offset(w - post, h), strokeWidth = 1.5f)
        // Inner shadow down both uprights, onto the back panel.
        drawRect(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent), startX = post, endX = post + 22.dp.toPx()), topLeft = androidx.compose.ui.geometry.Offset(post, 0f), size = androidx.compose.ui.geometry.Size(22.dp.toPx(), h))
        drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f)), startX = w - post - 22.dp.toPx(), endX = w - post), topLeft = androidx.compose.ui.geometry.Offset(w - post - 22.dp.toPx(), 0f), size = androidx.compose.ui.geometry.Size(22.dp.toPx(), h))
        // The crown along the top.
        val crown = 10.dp.toPx()
        drawRect(Brush.verticalGradient(pal.topFace + pal.front.take(1)), size = androidx.compose.ui.geometry.Size(w, crown))
        drawLine(pal.edge, androidx.compose.ui.geometry.Offset(0f, crown), androidx.compose.ui.geometry.Offset(w, crown), strokeWidth = 2f)
        drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent), startY = crown, endY = crown + 14.dp.toPx()), topLeft = androidx.compose.ui.geometry.Offset(0f, crown), size = androidx.compose.ui.geometry.Size(w, 14.dp.toPx()))
    }
}


/** Update 228 (#17): a game going back onto the shelf: which one, its lap round the endless bookcase, its own motion. */
private class ShelfBack(
    val key: String,
    val lap: Int,
    val a: Animatable<Float, androidx.compose.animation.core.AnimationVector1D>,
    /** How far out it was when it started back (Update 826: what it has to hand over). */
    val start: Float = a.value
)

/**
 * Update 338: how slim a console's real spine scans are (width / height standing up), learnt from the ones that have
 * loaded — Voltcap's own spine for a game without a scan stands at that shape beside them (the pack's PS1 spine was half
 * as wide again as the real ones). Null until three have loaded.
 */
internal object RealSpineShape {
    private val seen = java.util.concurrent.ConcurrentHashMap<String, MutableMap<String, Float>>()
    private val shape = readableByAll { androidx.compose.runtime.mutableStateMapOf<String, Float>() }

    /**
     * (Sprint 525, the original Shelf's spine flicker: this shape sets every slot of the shelf (spineAspect), so each
     * change re-lays the whole shelf - every spine moving at once. It changed whenever a spine loaded: the same spine
     * counted again each time it came back into view, the median moving by a hair each time. Now each picture ([id]) counts
     * once, and the shape only changes when it moves by more than [SPINE_SHAPE_STEP] - so the shelf settles after its
     * first few real spines and stays put while you browse.)
     */
    fun note(platform: String, aspect: Float, id: String = "") {
        if (LookStyles.spineForAll()) return
        val byId = seen.getOrPut(platform) { java.util.concurrent.ConcurrentHashMap() }
        if (byId.size >= 40 || byId.containsKey(id)) return
        byId[id.ifEmpty { "#" + byId.size }] = aspect
        if (byId.size >= 3) {
            val now = shape[platform]
            val m = settledSpineShape(now, byId.values.toList()) ?: return
            if (now != m) {
                if (QaTrace.on) android.util.Log.e("VoltcapQA", "oldspine shape $platform ${now ?: "-"} -> $m (${byId.size} spines)")
                shape[platform] = m
            }
        }
    }

    fun of(platform: String?): Float? = platform?.let { shape[it] }
}

/** Sprint 525: how far (a share of it) the learnt spine shape must move before the shelf is laid out again. */
internal const val SPINE_SHAPE_STEP = 0.04f

/** Sprint 525: the shape to show - the median of [samples], or null to keep [now] when it is within [SPINE_SHAPE_STEP]. Pure. */
internal fun settledSpineShape(now: Float?, samples: List<Float>): Float? {
    if (samples.isEmpty()) return null
    val m = samples.sorted()[samples.size / 2]
    if (now != null && kotlin.math.abs(m - now) <= now * SPINE_SHAPE_STEP) return null
    return m
}

/** Sprint 525: what a spine picture measured when it last loaded (its shape standing up, and whether it was lying), by address. */
internal object SpineGeom {
    private val map = object : LinkedHashMap<String, Pair<Float, Boolean>>(128, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Pair<Float, Boolean>>?) = size > 1024
    }
    @Synchronized fun put(id: String, shape: Float, lying: Boolean) { map[id] = shape to lying }
    @Synchronized fun shape(id: String): Float? = map[id]?.first
    @Synchronized fun lying(id: String): Boolean? = map[id]?.second
}

/**
 * Sprint 525 (owner: "instrument the original Shelf spine-rendering path"; QA trace only, a few lines per change, nothing
 * per frame): which picture each standing spine shows and how it changed, logged as `oldspine <game> <event>` -
 * FIRST <kind>, SWAP a->b (another picture: generic for custom, a previous game's), REDECODE (the same picture again),
 * ENTER (composed again from nothing). Kinds: custom (your own cut), real (its spine scan), own-or-strip (Voltcap's).
 */
internal object OldSpineTrace {
    private val last = object : LinkedHashMap<String, Pair<String, String?>>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Pair<String, String?>>?) = size > 256
    }
    @Synchronized fun change(game: String, kind: String, id: String?): String? {
        val before = last.put(game, kind to id)
        return when {
            before == null -> "FIRST $kind"
            before.first == kind && before.second == id -> null
            before.first != kind -> "SWAP ${before.first}->$kind"
            else -> "REDECODE $kind"
        }
    }
    @Composable fun Track(game: String, kind: String, id: String?) {
        androidx.compose.runtime.LaunchedEffect(kind, id) {
            change(game, kind, id)?.let { android.util.Log.e("VoltcapQA", "oldspine $game $it") }
        }
        androidx.compose.runtime.DisposableEffect(game) {
            if (synchronized(this@OldSpineTrace) { last.containsKey(game) }) android.util.Log.e("VoltcapQA", "oldspine $game ENTER")
            onDispose { }
        }
    }
}

/** Update 505: the one style a spine's name is both measured and drawn in (size [s] sp, bold, centred, tight lines). */
internal fun spineNameStyle(base: androidx.compose.ui.text.TextStyle, s: Float): androidx.compose.ui.text.TextStyle =
    base.merge(androidx.compose.ui.text.TextStyle(fontSize = s.sp, fontWeight = FontWeight.Bold, lineHeight = (s * 1.05f).sp,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center))
