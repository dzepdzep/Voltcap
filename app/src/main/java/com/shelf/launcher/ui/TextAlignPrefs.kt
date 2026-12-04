package com.shelf.launcher.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout

/**
 * 774a (owner 29 Nov): configurable alignment of game / app names and of the category row / label.
 *
 * Two settings (Features.nameAlign, Features.categoryAlign; Settings › Home › Name & logo › Alignment), each "As designed"
 * by default - every layout then looks exactly as before. A global choice, and a layout's own with "Save changes for: Only this
 * layout" (LayoutOnly - the same mechanism every Home setting uses; nothing new to persist: backups, restarts, rescans and
 * layout changes keep it like any Features value).
 *
 * Text alignment only: where the name / the chips stand inside their OWN area - never the focus position (R1 Focus position),
 * never the artwork. A layout honours it only where it has such a horizontal area ([namesHonoured] / [categoryHonoured]); the 53
 * layouts' own designs (a terminal listing, a shelf of spines, a menu's column...) keep theirs, and Settings says so.
 */
internal enum class HAlign { START, CENTER, END;
    fun text(): TextAlign = when (this) { START -> TextAlign.Start; CENTER -> TextAlign.Center; END -> TextAlign.End }
    fun horizontal(): Alignment.Horizontal = when (this) { START -> Alignment.Start; CENTER -> Alignment.CenterHorizontally; END -> Alignment.End }
}

internal object TextAlignPrefs {
    /** Layouts whose game name line takes the choice: the Voltcap row's name line (FocusedLine). */
    val NAMES: Set<HomeLayout> = setOf(HomeLayout.CLASSIC)
    /** Layouts whose category row / current-category label takes the choice: the shared category bar (LauncherScreen
     *  CategoriesBar - the Voltcap row, Tile home, Grid and Layout Studio's flow). */
    val CATEGORY: Set<HomeLayout> = setOf(HomeLayout.CLASSIC, HomeLayout.TILES, HomeLayout.GRID, HomeLayout.CUSTOM)

    fun namesHonoured(layout: HomeLayout) = layout in NAMES
    fun categoryHonoured(layout: HomeLayout) = layout in CATEGORY

    /** The name's alignment: the choice, or the layout's own [design] with "As designed". Pure. */
    fun name(choice: Features.NameAlign, design: HAlign): HAlign = when (choice) {
        Features.NameAlign.AS_DESIGNED -> design
        Features.NameAlign.LEFT -> HAlign.START
        Features.NameAlign.CENTER -> HAlign.CENTER
        Features.NameAlign.RIGHT -> HAlign.END
    }

    /**
     * The category row's alignment: the choice, the layout's own [design] with "As designed", or - "Like the names" - the
     * names' alignment ([names], already resolved for this layout); on a layout whose names keep their design that is the
     * category's [design] too, so the row never moves on its own. Pure.
     */
    fun category(choice: Features.CategoryAlign, design: HAlign, names: HAlign?): HAlign = when (choice) {
        Features.CategoryAlign.AS_DESIGNED -> design
        Features.CategoryAlign.LEFT -> HAlign.START
        Features.CategoryAlign.CENTER -> HAlign.CENTER
        Features.CategoryAlign.RIGHT -> HAlign.END
        Features.CategoryAlign.MATCH_NAMES -> names ?: design
    }

    /** [name] with the setting's current value (reads state - recomposes on change). */
    fun nameNow(layout: HomeLayout, design: HAlign): HAlign =
        if (namesHonoured(layout)) name(Features.nameAlign.state.value, design) else design

    /**
     * The Voltcap row's name line (GameDock.FocusedLine): centred by design with Focus position Middle, else at the cards' left
     * edge; the carousel and "first game wide" keep the left start whatever is chosen (a centred / right name ran under the big
     * logo or the fixed capsule - update 144). Reads state.
     */
    /**
     * 810 (D452, pure): whether Classic draws the game's name on its own line by the row (what the alignment moves) - GameDock's
     * nameOnLine for the game you're on in the usual case: not with names hidden, nor inside a wide focused card (the banner names
     * it there), except past "first game wide"'s fixed capsule.
     */
    fun classicLineShown(placement: com.shelf.launcher.data.TitlePlacement, focusedWide: Boolean, pinnedFirst: Boolean): Boolean =
        placement != com.shelf.launcher.data.TitlePlacement.HIDDEN &&
            (placement != com.shelf.launcher.data.TitlePlacement.INSIDE || !focusedWide || pinnedFirst)

    /**
     * 812 (D452 - KONKR on 810: the preview still said 'Right' while Classic drew no name line at all - the 810 preview worked the
     * home's rule out again from the settings and missed the inputs only the row has: no cards, the wide card, a free banner, the
     * game you're on). The Voltcap row publishes what it really draws - whether the name has its own line, and where - and the
     * Settings preview shows exactly that (one source). Null until the row has been drawn (the preview then works it out).
     */
    class ClassicDrawn(val nameLine: Boolean, val align: HAlign)
    var classicDrawn by androidx.compose.runtime.mutableStateOf<ClassicDrawn?>(null)

    /** 812 (pure, D452): what the preview shows for the name on Classic - what the row drew when it has drawn, else [computed]. */
    fun classicPreview(drawn: ClassicDrawn?, computedLine: Boolean, computedAlign: HAlign): Pair<Boolean, HAlign> =
        if (drawn != null) drawn.nameLine to (if (drawn.nameLine) drawn.align else HAlign.START)
        else computedLine to (if (computedLine) computedAlign else HAlign.START)

    fun classicNameNow(carousel: Boolean, pinnedFirst: Boolean, focusCenter: Boolean): HAlign =
        if (carousel || pinnedFirst) HAlign.START else nameNow(HomeLayout.CLASSIC, if (focusCenter) HAlign.CENTER else HAlign.START)

    /**
     * [category] with the settings' current values. [names]: this layout's name alignment as drawn (null where the layout's
     * names don't take the choice - "Like the names" then follows the names' global choice where one is made, else the
     * category's own [design]). Reads state.
     */
    fun categoryNow(layout: HomeLayout, design: HAlign, names: HAlign?): HAlign {
        if (!categoryHonoured(layout)) return design
        val n = names ?: Features.nameAlign.state.value.takeIf { it != Features.NameAlign.AS_DESIGNED }?.let { name(it, design) }
        return category(Features.categoryAlign.state.value, design, n)
    }
}

internal fun Alignment.Horizontal.toHAlign(): HAlign = when (this) {
    Alignment.CenterHorizontally -> HAlign.CENTER
    Alignment.End -> HAlign.END
    else -> HAlign.START
}
