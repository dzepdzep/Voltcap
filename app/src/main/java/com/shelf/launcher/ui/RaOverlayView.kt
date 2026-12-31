package com.shelf.launcher.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import coil.load
import com.shelf.launcher.data.LightsTheme
import com.shelf.launcher.data.RaOverlayData
import com.shelf.launcher.data.perf.PerfConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The RetroAchievements overlay over a game. Collapsed: the compact summary — update 202: by default only the badge
 * of the pinned achievement (else the next one to go for) and a progress capsule; its name, description, totals, last
 * unlock, missables and next-one lines are each switched on separately (see bindSummaryLines). Tap it to
 * open a small panel: how far you are into the set on top, then what's left, only the missables or what
 * you've unlocked (tabs), each achievement with its badge, points and how many players have it, and a tap
 * on one loads its comments from RetroAchievements underneath it, scrollable. Tap outside or ✕:
 * collapses. Touch only - the window never takes focus, so the controller stays with the game.
 *
 * Every part can be switched off (Settings › Performance overlay › Achievements over games). The Voltcap
 * look uses the home screen's accent colour; off, it's the plain dark box.
 */
internal class RaOverlayView(
    context: Context,
    private val scope: CoroutineScope,
    private val onExpandedChange: (Boolean) -> Unit
) : FrameLayout(context) {
    private val d = context.resources.displayMetrics.density
    private fun px(dp: Float) = (dp * d).toInt()
    var expanded = false
        private set
    private var state: RaOverlayData.State? = null
    private var cfg: PerfConfig? = null
    private var tab = 0 // 0 = left, 1 = missables, 2 = unlocked; update 224: 3 = recommended, 4 = easiest, 5 = set list
    /**
     * Update 224 (#83): the open panel's ▲ ▼ step through what the list shows (one tap = another kind of list, not a
     * scroll). (#84 / #107) They quiet down when untouched (IdleFade, Settings › Overlay › Auto-fade controls) and stay
     * tappable.
     */
    private val modeArrows = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    private val modeFade = IdleFade(modeArrows)
    /** Rows with their comments open: "pin:<id>" for the pinned row, "<id>" in the list (update 91: they shared one
     *  id, so after opening the pinned one's comments the same achievement's list row needed two taps). */
    private val openComments = mutableSetOf<String>()
    /** 838 (D696): comments read once this session, so a list drawn again has them at once. */
    private val readComments = HashMap<Int, List<Pair<String, String>>>()
    /** 838 (D696): what the open panel was last drawn from. */
    private var drawnFrom: Any? = null

    /**
     * Update 496 (QA only, QaOverlayFixture): made-up content drawn by the real overlay inside Voltcap — no game, no
     * RetroAchievements request, no pin saved. Null in normal use.
     */
    internal var fixture: OverlayFixture? = null
    /** Update 496: the pinned row's comments box (it gives up room last when the open panel doesn't fit). */

    private val accent get() = LightsTheme.accent or 0xFF000000.toInt()
    private val gold = 0xFFFFC94D.toInt()

    // Collapsed: [badge] [bar / text]
    private val summaryBox = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        val pad = px(8f)
        setPadding(pad, pad / 2, pad, pad / 2)
    }
    private val summaryBadge = ImageView(context).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
    private val summaryBar = CapsuleBar(context)
    /**
     * Update 202: the summary's parts are their own lines (they were one text, so a long description or missables list
     * just ran on and the box got cut off at the bottom). Each has a line limit and ends in "…"; each is switched on its
     * own (Settings › Overlay › Achievements over games, and the in-game overlay panel).
     */
    private fun summaryLine(sp: Float, color: Int, lines: Int, bold: Boolean = false) = TextView(context).apply {
        setTextColor(color)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        // (Update 495, rule 11: a little wider. The summary stays a compact HUD over the game, so its longer parts keep a line
        // limit; the whole text is one tap away in the opened panel, where nothing is shortened.)
        maxWidth = px(SUMMARY_MAX_W_DP)
        maxLines = lines
        ellipsize = TextUtils.TruncateAt.END // qa-ok: TRUNCATE (HUD over the game; the whole text is in the opened panel)
        visibility = View.GONE
    }
    private val sumName = summaryLine(11f, Color.WHITE, 3, bold = true) // (Update 495: 3 lines — whole titles)
    private val sumDesc = summaryLine(10f, 0xCCFFFFFF.toInt(), 3)
    private val sumTotals = summaryLine(11f, 0xFFFFC94D.toInt(), 1, bold = true)
    private val sumLast = summaryLine(10f, 0xFF5BD68A.toInt(), 1)
    private val sumMissables = summaryLine(10f, 0xFFFFB547.toInt(), 3)
    private val sumNext = summaryLine(11f, Color.WHITE, 3, bold = true)
    private val sumWhy = summaryLine(10f, 0x99FFFFFF.toInt(), 1)
    /**
     * Update 496: the open panel never runs past the screen. With the pinned row's comments open (up to [PINNED_COMMENTS_MAX]
     * of the screen) on top of the header, the tabs and the list (half the screen), it did — the tabs were cut and the list
     * fell off the bottom (QA fixture, Thor). The list gives up the room it needs (it scrolls), down to [LIST_MIN_DP].
     */
    private val panel = object : LinearLayout(context) {
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val lp = scroll.layoutParams
            val maxH = (resources.displayMetrics.heightPixels * PANEL_MAX_H).toInt()
            if (lp == null) { super.onMeasure(widthMeasureSpec, heightMeasureSpec); return }
            val want = (resources.displayMetrics.heightPixels * 0.5f).toInt()
            lp.height = want
            val pinWant = (resources.displayMetrics.heightPixels * PINNED_FRAME_MAX).toInt()
            pinnedFrame.maxPx = pinWant
            val free = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
            // (Measured first without a height limit: the whole content's height, then the list trimmed to fit, then the
            // pinned section; both keep scrolling, so nothing is lost. Update 497, D294 at text ×1.6: only the pinned row's
            // comments could give way before — its name and description, the header and the tabs did not, so the tabs and
            // the list were still pushed past the screen. Now the WHOLE pinned section ([pinnedFrame]: name, description,
            // comments) scrolls in one box and gives way, and as a last step the list goes below its usual minimum: the
            // header, ✕ and the tabs always stay on screen.)
            super.onMeasure(widthMeasureSpec, free)
            val pinH = if (pinnedFrame.visibility == View.VISIBLE) pinnedFrame.measuredHeight else 0
            val fixed = measuredHeight - pinH - want
            val (listH, pinMax) = overlayPanelFit(maxH, fixed, pinH, want, px(LIST_MIN_DP), px(PINNED_MIN_DP), px(LIST_FLOOR_DP))
            if (listH != want || pinMax != pinH) {
                lp.height = listH
                if (pinH > 0) pinnedFrame.maxPx = pinMax
                super.onMeasure(widthMeasureSpec, free)
            }
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        }
    }.apply {
        orientation = LinearLayout.VERTICAL
        visibility = View.GONE
        val pad = px(10f)
        setPadding(pad, pad, pad, pad)
    }
    private val header = TextView(context).apply {
        setTextColor(Color.WHITE); setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); setTypeface(typeface, Typeface.BOLD)
        // (Update 495, rule 11: the game's whole name, on two lines when long — it was cut to one with "…".)
    }
    private val headerBar = CapsuleBar(context)
    private val headerStats = TextView(context).apply { setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f) }
    private val tabs = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
    /** The pinned achievement (the one you're working on), on top of the open panel. */
    private val pinnedBox = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    /** Update 497 (D294): the whole pinned section in one scrolling box that gives way at large text (see [panel]). */
    private val pinnedFrame = MaxHeightScroll(context, Int.MAX_VALUE / 4).apply {
        isVerticalScrollBarEnabled = true; visibility = View.GONE; addView(pinnedBox)
    }
    private val list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    private val scroll = ScrollView(context).apply { addView(list); isVerticalScrollBarEnabled = true }

    init {
        // The summary goes first: the service puts its drag handler on child 0.
        summaryBox.addView(summaryBadge, LinearLayout.LayoutParams(px(34f), px(34f)).apply { marginEnd = px(8f) })
        summaryBox.addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(summaryBar, LinearLayout.LayoutParams(px(150f), px(6f)).apply { bottomMargin = px(2f); topMargin = px(2f) })
            // Update 202: one view per part, in the order they read (see summaryLine).
            listOf(sumName, sumDesc, sumTotals, sumLast, sumMissables, sumNext, sumWhy).forEach { v ->
                addView(v, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = px(1f) })
            }
        })
        addView(summaryBox)
        val top = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(header, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            // (Update 501, GT78 at text ×1.6: the ▲ ▼ list switch sat at the end of the tab row and covered its last tab.
            // It lives up here beside ✕ now, and the tabs have the row's whole width.)
            addView(modeArrows)
            addView(TextView(context).apply {
                text = "✕"; setTextColor(Color.WHITE); setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                setPadding(px(10f), 0, px(4f), 0)
                setOnClickListener { collapse() }
            })
        }
        // Update 202: the open panel is as wide as its list (320 dp), whatever room the window offers — the bar and the
        // pinned row used to stretch to whatever width they were given (the window now measures at the screen's width).
        panel.addView(top, LinearLayout.LayoutParams(px(320f), LinearLayout.LayoutParams.WRAP_CONTENT))
        panel.addView(headerBar, LinearLayout.LayoutParams(px(320f), px(8f)).apply { topMargin = px(6f) })
        panel.addView(headerStats, LinearLayout.LayoutParams(px(320f), LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = px(4f) })
        panel.addView(pinnedFrame, LinearLayout.LayoutParams(px(320f), LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = px(8f) })
        // (Update 224: the tabs on the left, the ▲ ▼ list switch at the right of the same row.)
        val tabRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(android.widget.HorizontalScrollView(context).apply {
                isHorizontalScrollBarEnabled = false
                addView(tabs)
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        listOf("▲" to -1, "▼" to 1).forEach { (label, step) ->
            modeArrows.addView(TextView(context).apply {
                text = label
                setTextColor(Color.WHITE); setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                gravity = Gravity.CENTER
                contentDescription = if (step < 0) "Previous list" else "Next list"
                background = GradientDrawable().apply { setColor(0x33FFFFFF); cornerRadius = 8 * d }
                setOnClickListener { stepMode(step) }
            }, LinearLayout.LayoutParams(px(34f), px(30f)).apply { marginStart = px(4f) })
        }
        panel.addView(tabRow, LinearLayout.LayoutParams(px(320f), LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = px(8f) })
        panel.addView(scroll, LinearLayout.LayoutParams(px(320f), (context.resources.displayMetrics.heightPixels * 0.5f).toInt()).apply { topMargin = px(6f) })
        addView(panel)
        summaryBox.setOnClickListener { if (!moved) expand() }
    }

    /** Overlay opacity at 100 %: the box is fully opaque (the window's own alpha alone left it see-through). Set by the service. */
    var solid = false
        set(v) { if (field != v) { field = v; cfg?.let { applyLook(it) } } }

    private fun applyLook(c: PerfConfig) {
        val a = if (solid) 0xFF000000.toInt() else 0xE6000000.toInt()
        background = if (c.raThemed) GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(blend(accent, 0xFF0A0B12.toInt(), 0.78f) and 0x00FFFFFF or a, (0x0A0B12) or a)
        ).apply { cornerRadius = 14 * d; setStroke(px(1f), (accent and 0x00FFFFFF) or 0x8C000000.toInt()) }
        else GradientDrawable().apply { setColor(if (solid) 0xFF000000.toInt() else 0xC8000000.toInt()); cornerRadius = 10 * d }
        summaryBar.colors(if (c.raThemed) accent else gold, gold)
        headerBar.colors(if (c.raThemed) accent else gold, gold)
    }

    fun bind(st: RaOverlayData.State, c: PerfConfig) {
        state = st; cfg = c
        applyLook(c)
        if (!c.raUnlockedTab && tab == 2) tab = 0
        val pin = pinnedOf(st)
        bindSummaryLines(st, c, pin)
        val p = if (st.total > 0) st.unlocked / st.total.toFloat() else 0f
        summaryBar.progress = p
        summaryBar.visibility = if (c.raProgressBar) View.VISIBLE else View.GONE
        // The badge: the pinned one, else (with Last unlock on) the last unlock for a while, otherwise the next one to go
        // for. Update 202: the next one's badge no longer needs the "Next achievement line" (it's the featured badge now).
        val last = if (c.raLastUnlock) st.lastUnlockBadge else null
        val badge = pin?.badge ?: last ?: st.nextBadge
        // Only an unlocked one is shown in colour: the pinned / next one is still to get, so grey like RetroAchievements' locked badges.
        val stillLocked = badge != null && last != badge
        if (c.raBadges && badge != null) {
            summaryBadge.visibility = View.VISIBLE
            if (stillLocked) { summaryBadge.colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) }); summaryBadge.imageAlpha = 150 }
            else { summaryBadge.colorFilter = null; summaryBadge.imageAlpha = 255 }
            summaryBadge.load(badge) { crossfade(true); size(px(34f)) }
            summaryBadge.background = GradientDrawable().apply { cornerRadius = 7 * d; setColor(0x33FFFFFF) }
            summaryBadge.clipToOutline = true
            summaryBadge.outlineProvider = roundOutline(7f)
        } else summaryBadge.visibility = View.GONE
        // Update 202: everything switched off (or no badge to show): the totals line, so there's still a box to tap.
        if (summaryBadge.visibility != View.VISIBLE && summaryBar.visibility != View.VISIBLE &&
            listOf(sumName, sumDesc, sumTotals, sumLast, sumMissables, sumNext, sumWhy).none { it.visibility == View.VISIBLE }
        ) show(sumTotals, totalsText(st, c))
        // (838, D696: music pausing or a box moving gives this the same data again - the comments being read closed.)
        if (expanded && drawnFrom != panelKey(st, c)) rebuild()
    }

    private fun panelKey(st: RaOverlayData.State, c: PerfConfig): Any =
        listOf(st, tab, pinnedOf(st)?.id, c.raProgressBar, c.raPoints, c.raThemed, c.raMissables, c.raUnlockedTab, c.raBadges, accent)

    /** Update 202: [v] shows [text], or is gone when there's nothing to show. */
    private fun show(v: TextView, text: CharSequence?) {
        if (text.isNullOrBlank()) { v.visibility = View.GONE; v.text = "" } else { v.text = text; v.visibility = View.VISIBLE }
    }

    /** Update 202: "🏆 37/75 · 49 %" (+ " · 227/616 pts" with Points on). */
    private fun totalsText(st: RaOverlayData.State, c: PerfConfig): String {
        val pct = if (st.total > 0) st.unlocked * 100 / st.total else 0
        return "🏆 ${st.unlocked}/${st.total} · $pct %" + (if (c.raPoints) " · ${st.points}/${st.totalPoints} pts" else "")
    }

    /**
     * Update 202: the small overlay's lines, each one only when switched on. The featured achievement is the pinned one
     * (📌), else the next one worth going for (RaOverlayData: a missable you can still get, then the easiest left, then the
     * set's order) — the badge shows it; Name and Description add its name and what to do. Nothing is said twice: with the
     * next one already named, the Next line only says why it's the one, and the missables line leaves out names shown above.
     */
    private fun bindSummaryLines(st: RaOverlayData.State, c: PerfConfig, pin: RaOverlayData.Item?) {
        val mastered = st.total > 0 && st.unlocked == st.total
        val title = pin?.title ?: st.nextTitle
        val missable = if (pin != null) pin.missable else st.nextIsMissable
        val shown = mutableSetOf<String>()
        // Name
        if (c.raName && title != null) {
            show(sumName, if (pin != null) "📌 $title" else title)
            sumName.setTextColor(if (missable) 0xFFFFB547.toInt() else Color.WHITE)
            shown += title
        } else if ((c.raName || c.raTotals) && mastered) {
            show(sumName, "Mastered - every achievement unlocked")
            sumName.setTextColor(gold)
        } else show(sumName, null)
        // Description (of the same one)
        show(sumDesc, if (c.raDescription && title != null) (if (pin != null) pin.description else st.nextDescription) else null)
        // Totals: count · % · points
        show(sumTotals, if (c.raTotals) totalsText(st, c) else null)
        // Last unlock (for a while)
        show(sumLast, if (c.raLastUnlock) st.lastUnlock?.let { "✓ $it" } else null)
        // Next achievement line: "Next: …" and why that one. When it's already the named featured one, only the why.
        val nextNamed = pin == null && c.raName
        val nextTitle = st.nextTitle
        if (c.raNext && nextTitle != null) {
            if (nextNamed) show(sumNext, null)
            else {
                show(sumNext, "Next: $nextTitle")
                sumNext.setTextColor(if (st.nextIsMissable) 0xFFFFB547.toInt() else Color.WHITE)
                shown += nextTitle
            }
            show(sumWhy, st.nextWhy)
        } else { show(sumNext, null); show(sumWhy, null) }
        // Missables still to get: the count, and a few names not already shown above.
        show(sumMissables, if (c.raMissables && st.missablesLeft.isNotEmpty()) {
            val n = st.missablesLeft.size
            val others = st.missablesLeft.filter { it !in shown }
            val names = others.take(2).joinToString(", ") + if (others.size > 2) " +${others.size - 2}" else ""
            "⚠ $n missable${if (n == 1) "" else "s"} still to get" + if (names.isNotEmpty()) ": $names" else ""
        } else null)
    }

    /**
     * Update 202: which side the window frame's fold arrow sits on (-1 none, 0 start, 1 end), set by the service. The
     * small box keeps that side clear, so the arrow doesn't sit on the badge now that the box is only a badge high.
     */
    var arrowSide = -1
        set(v) {
            if (field == v) return
            field = v
            val pad = px(8f)
            val room = px(28f)
            summaryBox.setPaddingRelative(if (v == 0) room else pad, pad / 2, if (v == 1) room else pad, pad / 2)
        }

    fun expand() {
        if (expanded) return
        expanded = true
        summaryBox.visibility = View.GONE
        panel.visibility = View.VISIBLE
        rebuild()
        modeFade.poke()
        onExpandedChange(true)
    }

    /** Update 224 (#83): the lists the ▲ ▼ go through, in order (only those this overlay shows). */
    private fun modes(): List<Int> {
        val c = cfg
        val st = state
        return buildList {
            add(3); add(4); add(0)
            if (c?.raMissables == true || st?.left?.any { it.missable } == true) add(1)
            if (c?.raUnlockedTab != false) add(2)
            add(5)
        }
    }

    private fun stepMode(step: Int) {
        val m = modes()
        val i = m.indexOf(tab).let { if (it < 0) 0 else it }
        tab = m[(i + step).mod(m.size)]
        rebuild()
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        // (Update 224: any touch on the open panel brings the ▲ ▼ back; the touch still does what it does.)
        if (expanded && ev.actionMasked == MotionEvent.ACTION_DOWN) modeFade.poke()
        return super.dispatchTouchEvent(ev)
    }

    fun collapse() {
        if (!expanded) return
        expanded = false
        drawnFrom = null
        panel.visibility = View.GONE
        summaryBox.visibility = View.VISIBLE
        onExpandedChange(false)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        // A touch outside the open panel (the window watches for those) closes it.
        if (event.action == MotionEvent.ACTION_OUTSIDE) { collapse(); return true }
        return super.onTouchEvent(event)
    }

    /** Set by the service: the summary was dragged (not tapped), so don't open on release. */
    var moved = false

    private fun rebuild() {
        val st = state ?: return
        val c = cfg ?: return
        // (838, D696) Another list starts at its top, with nothing open; the same list drawn again (an unlock, a pin) keeps its
        // place and the comments being read.
        val sameList = (drawnFrom as? List<*>)?.getOrNull(1) == tab
        if (!sameList) { openComments.clear(); scroll.scrollTo(0, 0) }
        drawnFrom = panelKey(st, c)
        header.text = st.gameTitle
        // How far into the set, on top.
        val p = if (st.total > 0) st.unlocked / st.total.toFloat() else 0f
        headerBar.progress = p
        headerBar.visibility = if (c.raProgressBar) View.VISIBLE else View.GONE
        val pct = (p * 100).toInt()
        headerStats.text = android.text.SpannableStringBuilder().apply {
            val s0 = length
            append("${st.unlocked} / ${st.total}  ·  $pct %")
            setSpan(android.text.style.StyleSpan(Typeface.BOLD), s0, length, 0)
            setSpan(android.text.style.ForegroundColorSpan(gold), s0, length, 0)
            if (c.raPoints) {
                val s1 = length
                append("   ${st.points} / ${st.totalPoints} pts")
                setSpan(android.text.style.ForegroundColorSpan(0xCCFFFFFF.toInt()), s1, length, 0)
            }
            val left = st.total - st.unlocked
            if (left > 0) {
                val s2 = length
                append("   ·  $left to go")
                setSpan(android.text.style.ForegroundColorSpan(0x99FFFFFF.toInt()), s2, length, 0)
            }
        }
        pinnedBox.removeAllViews()
        val pin = pinnedOf(st)
        if (pin != null) {
            pinnedFrame.visibility = View.VISIBLE
            pinnedBox.addView(TextView(context).apply {
                text = "📌 PINNED — WORKING ON"
                setTextColor(if (c.raThemed) accent else gold); setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f); setTypeface(typeface, Typeface.BOLD)
            })
            pinnedBox.addView(row(pin, unlocked = pin.id in st.unlockedIds, c, pinnedRow = true))
        } else pinnedFrame.visibility = View.GONE
        tabs.removeAllViews()
        val missables = st.left.filter { it.missable }
        // Update 224 (#83): the lists made from the same data — Recommended: missables still to get first, then the most
        // commonly unlocked (players' unlock % — a hint of how easy, not a promise), then set order; Easiest: by that
        // unlock %; Set list: every achievement in the set's own order, unlocked ones marked.
        val byPercent = compareByDescending<RaOverlayData.Item> { it.percent ?: -1f }
        val recommended = missables + st.left.filter { !it.missable }.sortedWith(byPercent)
        val easiest = st.left.filter { it.percent != null }.sortedWith(byPercent)
        val labels = buildList {
            if (tab == 3) add(3 to "Recommended ${recommended.size}")
            if (tab == 4) add(4 to "Easiest ${easiest.size}")
            add(0 to "Left ${st.left.size}")
            if (c.raMissables || missables.isNotEmpty()) add(1 to "Missable ${missables.size}")
            if (c.raUnlockedTab) add(2 to "Unlocked ${st.unlockedList.size}")
            if (tab == 5) add(5 to "Set list ${st.all.size}")
        }
        labels.forEach { (i, label) ->
            val on = tab == i
            tabs.addView(TextView(context).apply {
                text = label
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                setTextColor(if (on) Color.BLACK else Color.WHITE)
                setTypeface(typeface, Typeface.BOLD)
                setPadding(px(10f), px(4f), px(10f), px(4f))
                background = GradientDrawable().apply {
                    setColor(if (on) (if (c.raThemed) accent else gold) else 0x33FFFFFF); cornerRadius = 50 * d
                }
                setOnClickListener { tab = i; rebuild() }
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginEnd = px(6f) })
        }
        list.removeAllViews()
        val items = when (tab) { 1 -> missables; 2 -> st.unlockedList; 3 -> recommended; 4 -> easiest; 5 -> st.all; else -> st.left }
        if (items.isEmpty()) {
            list.addView(TextView(context).apply {
                text = when (tab) {
                    1 -> "No missables left to get."
                    2 -> "Nothing unlocked yet - the first one is waiting."
                    4 -> "No unlock rates for what's left."
                    else -> "Nothing left - mastered!"
                }
                setTextColor(0xCCFFFFFF.toInt()); setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            })
        }
        items.forEach { item -> list.addView(row(item, unlocked = tab == 2 || (tab == 5 && item.id in st.unlockedIds), c)) }
    }

    private fun row(item: RaOverlayData.Item, unlocked: Boolean, c: PerfConfig, pinnedRow: Boolean = false): View {
        val openKey = if (pinnedRow) "pin:${item.id}" else item.id.toString()
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(px(6f), px(5f), px(6f), px(5f))
            background = GradientDrawable().apply {
                setColor(if (unlocked && c.raThemed) (accent and 0x00FFFFFF) or 0x22000000 else 0x18FFFFFF); cornerRadius = 8 * d
            }
        }
        val line = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        if (c.raBadges && item.badge != null) {
            line.addView(ImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                clipToOutline = true
                outlineProvider = roundOutline(6f)
                // Still to get: greyed, like RetroAchievements' own locked badges.
                if (!unlocked) { colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) }); imageAlpha = 150 }
                load(item.badge) { crossfade(true); size(px(32f)) }
            }, LinearLayout.LayoutParams(px(32f), px(32f)).apply { marginEnd = px(8f) })
        }
        val texts = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        texts.addView(TextView(context).apply {
            text = (if (item.missable && !unlocked) "⚠ " else "") + item.title + (if (c.raPoints) "  · ${item.points} pts" else "") +
                (item.percent?.let { "  · %.0f%%".format(it) } ?: "")
            setTextColor(if (item.missable && !unlocked) 0xFFFFB74D.toInt() else Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f); setTypeface(typeface, Typeface.BOLD)
            // (Update 495, rule 11: the panel's rows show the whole title and description — they were cut to 2 / 3 lines;
            // the list scrolls, so they have the room.)
        })
        item.description?.let {
            texts.addView(TextView(context).apply {
                text = it; setTextColor(0xCCFFFFFF.toInt()); setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            })
        }
        if (unlocked) item.earned?.let { e ->
            texts.addView(TextView(context).apply {
                text = "✓ " + earnedDayAndTime(e); setTextColor(0xFF5BD68A.toInt()); setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            })
        }
        line.addView(texts, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        // Pin / unpin while playing: the one you're working on stays on top (and in the small summary).
        val gid = state?.gameId
        if (!unlocked && gid != null) {
            val pinned = fixture?.let { it.pinnedId == item.id } ?: com.shelf.launcher.data.RaPin.isPinned(gid, item.id)
            line.addView(TextView(context).apply {
                text = if (pinned) "📌" else "📍"
                alpha = if (pinned) 1f else 0.55f
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                setPadding(px(10f), px(4f), px(4f), px(4f))
                contentDescription = if (pinned) "Unpin" else "Pin"
                setOnClickListener {
                    if (fixture != null) return@setOnClickListener // (QA fixture: nothing is pinned for real)
                    com.shelf.launcher.data.RaPin.toggle(gid, item.id); state?.let { s -> cfg?.let { c2 -> bind(s, c2) } }
                }
            })
        }
        box.addView(line)
        val comments = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        // (Update 493: the pinned row sits above the scrolling list, outside it — its opened comments ran on past the
        // screen's edge with no way to scroll to the rest. They scroll in a box of their own now, at most ~40 % of the
        // screen; list rows are inside the list's scroll already.)
        // (Update 493: the pinned row sits above the scrolling list, outside it. Update 497: its comments scroll with the
        // rest of the pinned section in [pinnedFrame] — one scroll, no box inside a box.)
        box.addView(comments)
        if (pinnedRow && fixture?.openPinned == true) openComments += openKey
        if (openKey in openComments) loadComments(item.id, comments)
        box.setOnClickListener {
            if (openKey in openComments) { openComments -= openKey; comments.removeAllViews() }
            else { openComments += openKey; loadComments(item.id, comments) }
        }
        return box.also {
            it.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { bottomMargin = px(4f) }
        }
    }

    /** The pinned achievement of this game, when pinned and shown (Overlay settings). */
    private fun pinnedOf(st: RaOverlayData.State): RaOverlayData.Item? {
        fixture?.let { f -> return f.pinnedId?.let { id -> st.all.firstOrNull { it.id == id } } }
        if (!com.shelf.launcher.data.Features.raShowPinned.value) return null
        val gid = st.gameId ?: return null
        val id = com.shelf.launcher.data.RaPin.pinnedFor(gid) ?: return null
        return st.all.firstOrNull { it.id == id }
    }

    private fun roundOutline(r: Float) = object : android.view.ViewOutlineProvider() {
        override fun getOutline(view: View, outline: android.graphics.Outline) {
            outline.setRoundRect(0, 0, view.width, view.height, r * d)
        }
    }

    private fun loadComments(id: Int, into: LinearLayout) {
        into.removeAllViews()
        readComments[id]?.let { l -> l.forEach { (who, text) -> addComment(into, who, text) }; return }
        val loading = TextView(context).apply {
            text = "Loading comments…"; setTextColor(0x99FFFFFF.toInt()); setTextSize(TypedValue.COMPLEX_UNIT_SP, COMMENT_NAME_SP)
        }
        into.addView(loading)
        fixture?.let { f -> into.removeAllViews(); f.comments.forEach { (who, text) -> addComment(into, who, text) }; return }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val creds = com.shelf.launcher.data.RaCredentialsStore(context).load() ?: return@runCatching null
                    com.shelf.launcher.data.RetroAchievementsRepository(com.shelf.launcher.data.createRetroAchievementsApi())
                        .fetchAchievementComments(creds.apiKey, id)
                }.getOrNull()
            }
            into.removeAllViews()
            val page = (result as? com.shelf.launcher.data.ra.RaResult.Ok)?.value
            val list = page?.comments.orEmpty()
            if (list.isEmpty()) {
                into.addView(TextView(context).apply {
                    // Update 144: a failed request says why (no connection, rejected key…), not "No comments yet."
                    text = when (result) {
                        null -> "Sign in to RetroAchievements to read comments."
                        is com.shelf.launcher.data.ra.RaResult.Error -> result.error.message
                        else -> "No comments yet."
                    }
                    setTextColor(0x99FFFFFF.toInt()); setTextSize(TypedValue.COMPLEX_UNIT_SP, COMMENT_NAME_SP)
                })
            }
            // (Update 492, owner: the pinned achievement's comments were much smaller than the same comments opened from the
            // Achievements list — 10 sp, name and text run together. They now read as there: the name and date in 11 sp, the
            // comment in 12 sp on its own lines, newest first, cleaned the same way. Only the opened panel; the pinned
            // summary over the game keeps its size.)
            val shown = list.sortedByDescending { it.Submitted ?: "" }.take(12).map { c ->
                ((c.User ?: "Someone") + (c.Submitted?.let(::earnedDay)?.let { "  ·  $it" } ?: "")) to cleanComment(c.CommentText.orEmpty())
            }
            if (shown.isNotEmpty()) readComments[id] = shown
            shown.forEach { (who, text) -> addComment(into, who, text) }
        }
    }

    /** One comment: the name and date, then the text on its own lines (shared by the real list and the QA fixture). */
    private fun addComment(into: LinearLayout, who: String, body: String) {
        into.addView(TextView(context).apply {
            text = who
            setTextColor(if (cfg?.raThemed == true) accent else gold); setTextSize(TypedValue.COMPLEX_UNIT_SP, COMMENT_NAME_SP)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(px(6f), px(5f), 0, 0)
        })
        into.addView(TextView(context).apply {
            text = body
            setTextColor(0xEEFFFFFF.toInt()); setTextSize(TypedValue.COMPLEX_UNIT_SP, COMMENT_TEXT_SP)
            setLineSpacing(0f, COMMENT_LINE_MULT) // (Update 493: the list's 16 sp lines for 12 sp text)
            setPadding(px(6f), px(1f), 0, px(4f))
        })
    }
}

/** Update 496 (QA only): what [RaOverlayView.fixture] shows instead of the real pin and comments. */
internal data class OverlayFixture(val pinnedId: Int?, val comments: List<Pair<String, String>>, val openPinned: Boolean)

private fun blend(a: Int, b: Int, t: Float): Int {
    fun ch(s: Int) = ((((a shr s) and 0xFF) * (1 - t)) + (((b shr s) and 0xFF) * t)).toInt() and 0xFF
    return (0xFF shl 24) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
}

/** Voltcap's progress capsule: a rounded track with an accent-to-gold charge and a bright tip. Drawn only on change. */
internal class CapsuleBar(context: Context) : View(context) {
    var progress = 0f
        set(v) { val c = v.coerceIn(0f, 1f); if (c != field) { field = c; invalidate() } }
    private var from = 0xFFFF6A00.toInt()
    private var to = 0xFFFFC94D.toInt()
    private val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x33FFFFFF }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tip = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val r = RectF()

    fun colors(a: Int, b: Int) { if (a != from || b != to) { from = a; to = b; invalidate() } }

    override fun onDraw(canvas: Canvas) {
        val h = height.toFloat()
        val w = width.toFloat()
        r.set(0f, 0f, w, h)
        canvas.drawRoundRect(r, h / 2, h / 2, track)
        if (progress <= 0f) return
        val fw = maxOf(h, w * progress)
        fill.shader = LinearGradient(0f, 0f, w, 0f, from, to, Shader.TileMode.CLAMP)
        r.set(0f, 0f, fw, h)
        canvas.drawRoundRect(r, h / 2, h / 2, fill)
        if (progress < 1f) {
            tip.alpha = 200
            canvas.drawCircle(fw - h / 2, h / 2, h * 0.32f, tip)
        }
    }
}

/** Update 492: the opened panel's comments at the Achievements list's sizes (AchievementDetailDialog: 11 / 12 sp). */
internal const val COMMENT_NAME_SP = 11f
internal const val COMMENT_TEXT_SP = 12f
/** Update 495: the in-game summary's width (dp); 260 before. */
internal const val SUMMARY_MAX_W_DP = 280f
/** Update 493: the list's line height (12 sp text on 16 sp lines, AchievementDetailDialog). */
internal const val COMMENT_LINE_MULT = 16f / 12f
/** Update 493: the pinned row's opened comments scroll within this share of the screen's height. */
internal const val PINNED_COMMENTS_MAX = 0.3f // (Update 496: 0.4 left the list no room on a 16:9 screen)
/** Update 496: the open panel's height at most (of the screen), and the list's least. */
internal const val PANEL_MAX_H = 0.94f
internal const val LIST_MIN_DP = 96f
internal const val PINNED_MIN_DP = 72f
/** Update 497 (D294): the pinned section's usual height (name, description and up to ~30 % of comments). */
internal const val PINNED_FRAME_MAX = 0.4f
/** Update 497 (D294): the list's last-resort minimum, so the tabs stay on screen at text ×1.6 on a short screen. */
internal const val LIST_FLOOR_DP = 56f

/** A ScrollView that grows with its content up to [maxPx], then scrolls. */
/**
 * Update 497 (D294): how the open panel shares the screen. [fixed]: the header, bar, stats, tabs and margins (never
 * shrunk); [pin]: the pinned section's height (0 = none); [list]: the list's usual height. Returns the list's height and
 * the pinned section's cap: the list gives way first (to [listMin]), then the pinned section (to [pinMin]), then the
 * list again (to [listFloor]) — so header, ✕ and tabs stay inside [maxH] whatever the text size.
 */
internal fun overlayPanelFit(maxH: Int, fixed: Int, pin: Int, list: Int, listMin: Int, pinMin: Int, listFloor: Int): Pair<Int, Int> {
    val avail = maxH - fixed
    if (pin + list <= avail) return list to pin
    var l = maxOf(minOf(list, listMin), avail - pin)
    if (pin + l <= avail) return l to pin
    val p = if (pin == 0) 0 else maxOf(minOf(pin, pinMin), avail - l)
    if (p + l > avail) l = maxOf(minOf(l, listFloor), avail - p)
    return l to p
}

internal class MaxHeightScroll(context: Context, var maxPx: Int) : ScrollView(context) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(maxPx, MeasureSpec.AT_MOST))
    }
}
