package com.shelf.launcher.ui

import com.shelf.launcher.data.dockHere
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.LayoutPresetStore
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.ShelfTheme

/**
 * Settings › Home › Layout & presets: pick the home layout, with two or three presets made for each one (a drawn
 * preview, what it is and what it changes, then Apply), and your own saved presets. Built-in presets set only the
 * layout, the game look and where things sit — never the theme. Applying never locks anything; the active preset
 * shows "(modified)" once any field it sets changes. 858: beside each built-in one a background that goes well with it
 * (PresetBackgrounds): a suggestion with its own button, never part of Apply.
 */
@Composable
internal fun PresetsCard(
    appearance: AppearanceSettings,
    theme: AppTheme,
    onAppearanceChange: (AppearanceSettings) -> Unit,
    onSelectTheme: (AppTheme) -> Unit
) {
    val context = LocalContext.current
    val store = remember { LayoutPresetStore(context.applicationContext) }
    // Bumped after every store change so lists and buttons re-read it.
    var rev by remember { mutableIntStateOf(0) }
    var naming by remember { mutableStateOf<String?>(null) }   // "" = new, else id being renamed
    var managing by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }

    @Suppress("UNUSED_EXPRESSION") rev
    val presets = store.all()
    val active = store.find(store.activeId())
    val modified = active != null && (store.isModified(appearance, theme) || com.shelf.launcher.data.PresetParts.changed(active.id, active.layout))
    val customs = store.customs()

    // (903: the first start's looks are put on the same way: PresetApplier.)
    val applier = rememberPresetApplier(store, appearance, theme, onAppearanceChange, onSelectTheme) { rev++ }
    fun push(r: Pair<AppearanceSettings, AppTheme?>) = applier.push(r)
    fun applyPreset(p: com.shelf.launcher.data.LayoutPreset, back: Int = -1) { notice = null; applier.apply(p, back) }

    // The layout whose presets are shown (starts on the one in use; picking another doesn't switch to it yet).
    // (863: or the one a settings search asked for)
    var browse by remember { mutableStateOf(presetsBrowse ?: appearance.homeLayout) }
    androidx.compose.runtime.SideEffect { presetsBrowse = null }
    // Your own preset picked in its list: shown (preview + what it does) until you press Apply.
    var chosenId by remember { mutableStateOf(active?.id?.takeIf { id -> customs.any { it.id == id } }) }
    val chosen = presets.firstOrNull { it.id == chosenId && !it.builtIn }

    ShelfCard {
        SectionLabel("Layout")
        MutedNote(
            "Where your games show on the home screen. Pick a layout to see its presets, made for it; " +
                "how each game is drawn (covers, cases, cartridges, discs) is Settings › Game look."
        )
        Spacer(Modifier.height(8.dp))
        // (Update 337: the 42 layouts in a box of their own that scrolls, so the picture under it stays in sight.)
        androidx.compose.foundation.layout.Box(
            Modifier.heightIn(max = 150.dp).verticalScroll(androidx.compose.foundation.rememberScrollState())
        ) {
        ChipFlow {
            com.shelf.launcher.data.HomeLayout.pickable.forEach { l ->
                val inUse = l == appearance.homeLayout
                // (Update 337: moving onto a layout with the D-pad shows its picture below.)
                Chip(
                    (if (inUse) "✓ " else "") + l.label, accent = l == browse,
                    modifier = Modifier.onFocusChanged { if (it.isFocused && browse != l) { browse = l; notice = null } }
                ) { browse = l; notice = null }
            }
        }
        }
        Spacer(Modifier.height(10.dp))
        // Update 337: what it looks like.
        LayoutPreview(browse)
        Spacer(Modifier.height(8.dp))
        Text(layoutBlurb(browse), color = ShelfTheme.colors.textPrimary.copy(alpha = 0.85f), fontSize = 13.sp, lineHeight = 17.sp)
        Spacer(Modifier.height(8.dp))
        if (browse != appearance.homeLayout) {
            Chip("Use ${browse.label} as it is", accent = false, enabled = !applier.applying) {
                notice = null
                onAppearanceChange(appearance.copy(homeLayout = browse))
            }
            MutedNote("Switches the layout and keeps your game look. Or pick one of its presets below.")
            Spacer(Modifier.height(10.dp))
        }
        // 860: the parts of the layout you're using - news, achievements, the game's clip, the music player - one press each.
        if (browse == appearance.homeLayout) {
            SectionLabel("On your home screen")
            Spacer(Modifier.height(6.dp))
            PartSwitches(appearance) { HomeEditState.open() }
            Spacer(Modifier.height(12.dp))
        }
        SectionLabel("Presets for ${browse.label}")
        Spacer(Modifier.height(6.dp))
        val builtIns = com.shelf.launcher.data.LayoutPresets.forLayout(browse)
        builtIns.forEach { p ->
            PresetDetails(p, appearance, theme, isActive = p.id == active?.id, modified = modified, applying = applier.applying,
                onApply = { applyPreset(p) }, background = { wide, settle ->
                    val all = com.shelf.launcher.data.PresetBackgrounds.all(p.id)
                    if (all.isNotEmpty()) SuggestedBackgrounds(all, appearance, here = p.layout == appearance.homeLayout, applying = applier.applying, wide = wide,
                        onUse = { i -> notice = null; onAppearanceChange(com.shelf.launcher.data.PresetBackgrounds.use(p.id, appearance, i)); rev++ },
                        onApplyWith = { i -> settle(); applyPreset(p, back = i) },
                        onBack = { onAppearanceChange(com.shelf.launcher.data.PresetBackgrounds.back(appearance)); rev++ })
                })
            Spacer(Modifier.height(8.dp))
        }
        // (Update 241, #110: Custom layout and the Pocket layouts have no presets of their own — say so, the heading stood alone.)
        if (builtIns.isEmpty()) {
            MutedNote("No presets are made for ${browse.label} — use it as it is, then set it up in its Layout options.")
            Spacer(Modifier.height(8.dp))
        }
        notice?.let { MutedNote(it); Spacer(Modifier.height(6.dp)) }
        Spacer(Modifier.height(6.dp))
        SectionLabel("Your presets")
        MutedNote("Your whole look saved under a name — layout, game look, where things sit, and your theme. Share one as a code.")
        Spacer(Modifier.height(6.dp))
        if (customs.isNotEmpty()) {
            ChipFlow {
                presets.filter { !it.builtIn }.forEach { p ->
                    val isActive = p.id == active?.id
                    val label = (if (isActive) "✓ " else "") + p.name + if (isActive && modified) " (modified)" else ""
                    Chip(label, accent = p.id == chosenId) { chosenId = if (chosenId == p.id) null else p.id; notice = null }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        if (chosen != null) {
            PresetDetails(chosen, appearance, theme, isActive = chosen.id == active?.id, modified = modified, applying = applier.applying,
                onApply = { applyPreset(chosen) })
            Spacer(Modifier.height(8.dp))
        }
        ChipFlow {
            Chip("Undo", accent = false, enabled = store.hasUndo()) {
                store.undo(appearance)?.let { push(it) }
            }
            // (858: also here, so it is found whichever layout's presets are open.)
            if (com.shelf.launcher.data.PresetBackgrounds.canGoBack(appearance)) Chip("Back to my background", accent = false) {
                onAppearanceChange(com.shelf.launcher.data.PresetBackgrounds.back(appearance)); rev++
            }
            Chip("Save as my preset…", accent = true, enabled = customs.size < LayoutPresetStore.MAX_CUSTOM) { naming = "" }
            Chip("Manage", accent = false, enabled = customs.isNotEmpty()) { managing = true }
            Chip("Paste a shared look", accent = false, enabled = customs.size < LayoutPresetStore.MAX_CUSTOM) {
                val clip = runCatching {
                    (context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager)
                        .primaryClip?.getItemAt(0)?.text?.toString()
                }.getOrNull().orEmpty()
                val added = store.importCode(clip)
                notice = if (added != null) "Added \"${added.name}\" — it's under Your presets." else "Copy a Voltcap look code first (it starts with ${LayoutPresetStore.CODE_PREFIX})."
                if (added != null) chosenId = added.id
                rev++
            }
        }
        if (customs.size >= LayoutPresetStore.MAX_CUSTOM) {
            Spacer(Modifier.height(6.dp))
            MutedNote("You can keep up to ${LayoutPresetStore.MAX_CUSTOM} of your own presets. Delete one to save another.")
        }
    }

    naming?.let { target ->
        var name by remember(target) { mutableStateOf(customs.firstOrNull { it.id == target }?.name ?: "My look ${customs.size + 1}") }
        val done = {
            if (target.isEmpty()) {
                val saved = store.saveCurrent(name, appearance, theme)
                notice = if (saved != null) "Saved \"${saved.name}\"." else "Preset limit reached."
            } else store.rename(target, name)
            naming = null
            rev++
        }
        ShelfDialog(
            icon = Icons.Filled.Edit,
            title = if (target.isEmpty()) "Save current look" else "Rename preset",
            subtitle = "Give it a name — it shows up with the presets above. Saves the look and layout options and the theme.",
            onDismiss = { naming = null },
            maxContentHeightFraction = 0.5f
        ) {
            ShelfTextField(name, { name = it.take(40) }, "Preset name", onSubmit = { done() })
            Spacer(Modifier.height(12.dp))
            Chip(if (target.isEmpty()) "Save" else "Rename", enabled = name.isNotBlank()) { done() }
        }
    }

    if (managing) {
        ShelfMenuDialog(title = "Your presets", subtitle = "Rename or delete.", onDismiss = { managing = false }) {
            if (customs.isEmpty()) MutedNote("No saved presets.")
            customs.forEach { c ->
                Row(
                    Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FullText(c.name, color = ShelfTheme.colors.textPrimary, fontSize = 14.sp,
                        modifier = Modifier.weight(1f))
                    Chip("Rename", accent = false) { managing = false; naming = c.id }
                    Chip("Share", accent = false) {
                        store.exportCode(c.id)?.let { code ->
                            runCatching {
                                val send = android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain")
                                    .putExtra(android.content.Intent.EXTRA_SUBJECT, "Voltcap look: ${c.name}")
                                    .putExtra(android.content.Intent.EXTRA_TEXT, code)
                                context.startActivity(android.content.Intent.createChooser(send, "Share ${c.name}").addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                            runCatching {
                                (context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager)
                                    .setPrimaryClip(android.content.ClipData.newPlainText("Voltcap look", code))
                            }
                        }
                    }
                    Chip("Delete", accent = false) { store.delete(c.id); rev++ }
                }
            }
            Spacer(Modifier.height(8.dp))
            Chip("Done") { managing = false }
        }
    }
}

/** 863: the layout Layout & presets opens on next (a settings search for an option of a layout you aren't using), else the one in use. */
internal var presetsBrowse: com.shelf.launcher.data.HomeLayout? = null

/** The chosen preset: a drawn preview, its explanation, what it changes, and Apply. */
@Composable
private fun PresetDetails(
    p: com.shelf.launcher.data.LayoutPreset,
    appearance: AppearanceSettings,
    theme: AppTheme,
    isActive: Boolean,
    modified: Boolean,
    applying: Boolean,
    onApply: () -> Unit,
    // (Told whether there's room beside the text, and what the preset's own Apply settles first.)
    background: @Composable (wide: Boolean, settle: () -> Unit) -> Unit = { _, _ -> }
) {
    // What the screen would look like: the preset applied to your settings (nothing is changed yet).
    val after = remember(p.id, appearance) { p.apply(appearance) }
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Side by side when there's room, else the preview on top.
        val wide = maxWidth > 460.dp
        val preview: @Composable (Modifier) -> Unit = { m ->
            // Update 162: the preset's own game look switches, carousel and layout options (else as they are now).
            val f = com.shelf.launcher.data.Features
            PresetPreview(
                layout = after.homeLayout,
                background = after.backgroundStyle,
                focusEffect = after.focusEffect,
                cardScale = when (after.cardSize) {
                    com.shelf.launcher.data.CardSize.SMALL -> 0.85f
                    com.shelf.launcher.data.CardSize.MEDIUM -> 1f
                    com.shelf.launcher.data.CardSize.LARGE -> 1.15f
                },
                showLegend = after.showLegend,
                modifier = m,
                art = after.cardArtType,
                corners = after.cardCorners,
                tiles = p.look?.tiles ?: f.squareTiles.state.value,
                spines = p.look?.spines ?: f.spineLook.state.value,
                carts = p.look?.carts ?: f.cartsOnly.state.value,
                // (Update 241, #110: as applyPresetExtras sets it — a preset's Cartridges & discs / Discs look always
                // comes with the 3D finish, whatever its models switch says.)
                models = p.look?.let {
                    after.cardArtType == com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC || after.cardArtType == com.shelf.launcher.data.CardArtType.DISC
                } ?: (f.modelFinish.state.value != ModelFinish.OFF),
                carousel = presetCarousel(p, after.homeLayout),
                options = p.features,
                // (Update 241, #110: where the row sits, the game you're on and the others, and Tile home's size — the
                // previews of "Big tiles", "Big tile home" and "Cover shelf" were the same picture as their standard one.)
                dock = after.dockHere,
                focusCenter = after.focusPosition == com.shelf.launcher.data.FocusPosition.CENTER,
                focusedWide = after.focusedCardStyle != com.shelf.launcher.data.FocusedCardStyle.COVER,
                dimOthers = after.otherGamesLook != com.shelf.launcher.data.OtherGamesLook.NORMAL,
                tiltOthers = after.tiltOthers,
                tileScale = after.tileScale / 100f,
                parts = if (p.layout != null && com.shelf.launcher.data.PresetParts.keepsYours(p.id, p.layout)) emptyList() else p.parts
            )
        }
        // Lists with games from several consoles (Recently played, Favourites…): the same look, or plain covers.
        val media = after.cardArtType.wantsMedia()
        var mixToo by remember(p.id) { mutableStateOf(true) }
        val settle = {
            if (media) com.shelf.launcher.data.Features.mixedArt.value =
                if (mixToo) com.shelf.launcher.ui.MixedArt.AS_CHOSEN else com.shelf.launcher.ui.MixedArt.COVER
        }
        val text: @Composable () -> Unit = {
            Text(p.name, color = ShelfTheme.colors.textPrimary, fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(p.description, color = ShelfTheme.colors.textPrimary.copy(alpha = 0.85f), fontSize = 13.sp, lineHeight = 17.sp)
            Spacer(Modifier.height(6.dp))
            MutedNote(presetChanges(p, appearance, after, theme))
            if (media) {
                Spacer(Modifier.height(6.dp))
                Chip(
                    if (mixToo) "✓ Also in mixed lists" else "Mixed lists: plain covers", accent = mixToo
                ) { mixToo = !mixToo }
                MutedNote(
                    if (mixToo) "Recently played, Favourites and other lists with several consoles show the same look, each game in its own shape."
                    else "Lists with several consoles show plain covers, all one size."
                )
            }
            Spacer(Modifier.height(8.dp))
            val apply = { settle(); onApply() }
            when {
                applying -> Chip("Applying…", enabled = false) {}
                isActive && !modified -> Chip("✓ In use", accent = false, enabled = false) {}
                isActive -> Chip("Reset to preset") { apply() }
                else -> Chip("Apply") { apply() }
            }
        }
        val box = Modifier.fillMaxWidth().voltSurface(uiRounded(14.dp), alpha = 0.85f).padding(12.dp)
        // (The suggested background runs under both: beside the picture it left the room under it empty.)
        if (wide) Column(box) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                preview(Modifier.width(220.dp))
                Column(Modifier.weight(1f)) { text() }
            }
            background(true, settle)
        } else Column(box) {
            preview(Modifier.widthIn(max = 420.dp))
            Spacer(Modifier.height(10.dp))
            text()
            background(false, settle)
        }
    }
}

/**
 * 858 / 862: the backgrounds that go well with a preset - the one shown with its picture, its name and why, and a button of its own; the
 * others behind "N more". [here]: the preset's layout is the one in use, so a press on a picture changes the background right away; else it
 * picks the one the button applies with the preset. Without a button when the layout's own background is part of it.
 */
@Composable
private fun SuggestedBackgrounds(
    all: List<com.shelf.launcher.data.PresetBackground>, appearance: AppearanceSettings, here: Boolean, applying: Boolean, wide: Boolean,
    onUse: (Int) -> Unit, onApplyWith: (Int) -> Unit, onBack: () -> Unit
) {
    val P = com.shelf.launcher.data.PresetBackgrounds
    val onAt = if (here) all.indexOfFirst { P.isOn(it, appearance) } else -1
    var picked by remember(all) { androidx.compose.runtime.mutableIntStateOf(0) }
    var open by remember(all) { mutableStateOf(false) }
    // (923: read at the press - a press that came right after a pick still put the one before it on.)
    fun now() = if (onAt >= 0) onAt else picked.coerceIn(0, all.lastIndex)
    val at = now()
    val b = all[at]
    val buttons: @Composable () -> Unit = {
        when {
            onAt >= 0 -> {
                Chip("✓ This background", accent = false, enabled = false) {}
                if (P.canGoBack(appearance)) Chip("Back to my background", accent = false) { onBack() }
            }
            here -> Chip("Use this background", accent = false, enabled = !applying) { onUse(now()) }
            else -> Chip("Apply with this background", accent = false, enabled = !applying) { onApplyWith(now()) }
        }
        if (all.size > 1) Chip(if (open) "Show less" else "${all.size - 1} more backgrounds", accent = false) { open = !open }
    }
    Spacer(Modifier.height(10.dp))
    androidx.compose.material3.HorizontalDivider(color = ShelfTheme.colors.textPrimary.copy(alpha = 0.10f))
    Spacer(Modifier.height(10.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        b.scene?.let { t -> SceneStill(t, Modifier.width(80.dp).height(46.dp).clip(uiRounded(8.dp))) }
        Column(Modifier.weight(1f)) {
            Text((if (b.pickable) "Goes well with it: " else "Background: ") + b.name, color = ShelfTheme.colors.textPrimary, fontSize = 13.sp,
                lineHeight = 17.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            MutedNote(b.why)
        }
        // (Two buttons one over the other: beside the words they'd leave no room for them.)
        if (b.pickable && wide) Column(Modifier.widthIn(max = 220.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) { buttons() }
    }
    if (b.pickable && !wide) {
        Spacer(Modifier.height(6.dp))
        ChipFlow { buttons() }
    }
    if (open) {
        Spacer(Modifier.height(10.dp))
        @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            all.forEachIndexed { i, s ->
                val colours = when {
                    s.swatch.isNotEmpty() -> s.swatch.map { androidx.compose.ui.graphics.Color(it) }
                    s.style == com.shelf.launcher.data.BackgroundStyle.BLACK -> List(2) { androidx.compose.ui.graphics.Color.Black }
                    s.scene == null -> listOf(ShelfTheme.colors.accent.copy(alpha = 0.7f), ShelfTheme.colors.secondary.copy(alpha = 0.5f))
                    else -> emptyList()
                }
                ScenePickerTile(s.name, selected = i == at, theme = s.scene, swatch = colours) {
                    picked = i
                    if (here && i != onAt && !applying) onUse(i)
                }
            }
        }
        MutedNote(if (here) "One press puts it on. Your own background is one press away again." else "Pick one, then \"Apply with this background\".")
    }
}

/** What a home layout is, in a sentence (Settings › Home › Layout & presets). */
internal fun layoutBlurb(l: com.shelf.launcher.data.HomeLayout): String = when (l) {
    com.shelf.launcher.data.HomeLayout.CLASSIC -> "Voltcap row: one row of games along the screen, the game you're on bigger, its name and info next to the row."
    com.shelf.launcher.data.HomeLayout.TILES -> "Tile home: big square tiles in one row, the name above the one you're on, round shortcut buttons under them."
    com.shelf.launcher.data.HomeLayout.HERO -> "Hero carousel: the game's art full screen, a curved column of games beside it, pages of info with ◀ ▶."
    com.shelf.launcher.data.HomeLayout.GRID -> "Grid: the whole category as a grid that fills the screen. ◀ ▶ ▲ ▼ move."
    com.shelf.launcher.data.HomeLayout.TV -> "TV room: the game plays on an old TV in a lit room, the games beside it, its story underneath."
    com.shelf.launcher.data.HomeLayout.DASH -> "Dashboard: glass panels — a round-button menu, the game big in Now playing, Quick access, player and status cards."
    com.shelf.launcher.data.HomeLayout.LIVE -> "Live tiles: flat tiles on a pale backdrop, category words on top, one big tile and four small, coloured shortcut tiles."
    com.shelf.launcher.data.HomeLayout.SIDE -> "Side menu: a dark menu with an emblem on the left, the game's art behind, the games along the bottom."
    com.shelf.launcher.data.HomeLayout.CROSS -> "Cross menu: categories as icons across the screen, the games as a list going down. ◀ ▶ category, ▲ ▼ game."
    com.shelf.launcher.data.HomeLayout.SPOT -> "Spotlight: the game's art full screen, small tiles on top, a big title, Play and activity cards."
    com.shelf.launcher.data.HomeLayout.BAR -> "Icon bar: shortcut icons along the top, a row of square tiles with the selected one big, Start under it."
    com.shelf.launcher.data.HomeLayout.HUB -> "Console hub: the game's art full screen, tiles with the one you're on big, and Play / Achievements / Details cards under them."
    com.shelf.launcher.data.HomeLayout.RESUME -> "Resume & discover: the game you're on as a big square with shortcut tiles under it, the next games in a row, Discover cards."
    com.shelf.launcher.data.HomeLayout.CHAN -> "Channel grid: pages of wide tiles on a pale backdrop, a curved bar with the clock, round buttons at the sides."
    com.shelf.launcher.data.HomeLayout.CIRCUIT -> "Circuit board: Voltcap's own — your games as chips zig-zagging along a glowing power line, the one you're on powered up, a readout and a power switch to play."
    // Update 146.
    com.shelf.launcher.data.HomeLayout.LIBRARY -> "Library panel: the game you're on in a panel on the left — cover, play time, achievements, Details and Play — and a grid of the category's games on the right, tabs on top."
    // (Update 162: the tool strip, the bottom panel and the carousel views it has now.)
    com.shelf.launcher.data.HomeLayout.STACKS -> "Case stacks: the game you're on as a big case in the middle, the others as stacks of spines left and right (or the carousel, like its Box flow), a tool strip on top and a panel along the bottom."
    // Update 151: the history look.
    com.shelf.launcher.data.HomeLayout.TIMELINE -> "Timeline: your games as a history, a row for each month or year by when you last played them (or release year, or when added)."
    com.shelf.launcher.data.HomeLayout.ARCADE -> "Arcade cabinets: your games as arcade machines — upright, candy, neo-retro or bartop — their gameplay on the screens, their logos on the lit marquees, their art on the side panels. Showcase: the one you're on big, a row of small machines; Arcade hall: the machines standing round the room."
    com.shelf.launcher.data.HomeLayout.CONSOLES -> "Console stack: your consoles as a pile of consoles; the one you're on slides out its games."
    com.shelf.launcher.data.HomeLayout.DISCS -> "Disc station: one disc player — the game you're on is the disc in the tray, ejected and swapped as you move, its name, play time, achievements and a few lines about it beside it."
    // Update 158.
    com.shelf.launcher.data.HomeLayout.HERO_TILES -> "Hero tiles: the game you're on as a big picture across the top, one or two rows of square tiles under it, an app dock and round buttons along the bottom."
    // Update 158: the two-screen layouts.
    com.shelf.launcher.data.HomeLayout.TWIN_SHOWCASE -> "Twin showcase: for two screens — the game you're on as its big picture on top, moving out and in as you move; square icons in one, two or three rows on the second screen, running on to the right. With one screen, both halves show together."
    com.shelf.launcher.data.HomeLayout.TWIN_DESK -> "Twin desk: for two screens — a clock and this month's calendar on squared paper on top, your games as wide panels with round buttons on the second screen. With one screen, both halves show together."
    com.shelf.launcher.data.HomeLayout.TWIN_ICONS -> "Twin icons: for two screens — the game you're on as a big framed icon on top, a grid of square icons with tool buttons and an Open bar on the second screen. With one screen, both halves show together."
    // Update 158: Record crate.
    com.shelf.launcher.data.HomeLayout.CRATE -> "Record crate: your games as record sleeves in a wooden crate. Flip through them; the one you're on lifts out and its record slides out and turns. Its name, play time, achievements and Play beside it."
    // Update 158: Card binder.
    com.shelf.launcher.data.HomeLayout.CARDS -> "Card binder: your games as collectible cards — the cover in a framed window, the console as its type, time played, achievements and rarity stars at the bottom. The one you're on stands big in the middle, the others fan out like a hand; Y turns it over."
    // Update 176.
    // Update 181.
    com.shelf.launcher.data.HomeLayout.POCKET_CLASSIC -> "Pocket classic: a 2004-style two-screen pocket menu — a clock and this month's calendar on top; the game you're on, Achievements, your category and All categories as flat panels below, three tiny icons for Settings, Statistics and Sleep."
    // Update 202.
    com.shelf.launcher.data.HomeLayout.GREENCORE -> "Green Core (2001): A dark green machine-dashboard: a living sphere of light on the left, angled menu panels on the right (inspired by the 2001 console dashboard)."
    // Update 202.
    com.shelf.launcher.data.HomeLayout.POCKET -> "Pocket Quest: A full-screen game menu in the style of the great 32-bit handheld RPGs: a big showcase of the game you're on, layered blue panels with gold edges, a row of games along the bottom, pixel-art scenery behind."
    com.shelf.launcher.data.HomeLayout.POCKET_RIBBON -> "Pocket ribbon: a 2008-style two-screen pocket menu — a framed picture on top; a row of square icons below with the one you're on in the middle, its name in a speech bubble and a START tab, your categories first and their games inside."
    com.shelf.launcher.data.HomeLayout.CUSTOM -> "Layout Studio: a home screen made by anyone — import a .vclayout file, or make your own (Layout options › How to make one). Starts with the Neon drift example."
    com.shelf.launcher.data.HomeLayout.SHELF -> "Game shelf: your games as spines on a bookcase, the one you're on pulled out to show its front. ◀ ▶ along, ▲ ▼ to the shelf above / below."
    // (Update 239, #93.)
    com.shelf.launcher.data.HomeLayout.CUBE -> "Cube menu: a translucent cube whose sides are your categories (its top Apps, its bottom Settings). ◀ ▶ turn it, A opens a face: the cube docks out of the way and the games fill the screen; B brings the big cube back."
    // Update 330.
    com.shelf.launcher.data.HomeLayout.BOX -> "Cardboard box: looking down into cardboard storage boxes — two tightly packed rows of cases, spines up, more boxes when one is full; the one you're on comes up out of its slot and its window opens beside it."
    com.shelf.launcher.data.HomeLayout.ORBIT -> "Orbit deck (1995): your games as discs on an orbit round a glowing core in deep space — the one you're on at the front, big and spinning. Its window is a CD-player terminal."
    com.shelf.launcher.data.HomeLayout.AIRY -> "Airy home (1999): a light, airy row of rounded tiles under drifting bubbles with a small pixel display of the game you're on. Its window is a floating panel with big round buttons."
    com.shelf.launcher.data.HomeLayout.NIGHT -> "Night menu (2006): your games as slanted bars under a full moon over water, the one you're on framed big beside them. Its window is a set of angular status panels."
    com.shelf.launcher.data.HomeLayout.STORAGE -> "Storage boxes: each category a storage box of small game icons on its own wallpaper, the game you're on big in a preview beside it; past the box's edge the next box slides in."
    com.shelf.launcher.data.HomeLayout.FILESELECT -> "File select (1996): your games as chunky save-file blocks on a deep blue screen, a page at a time — each with its cover, name, stars for achievements and time played; the one you're on bounces."
    com.shelf.launcher.data.HomeLayout.CASEFLOW -> "Case flow: your games as real 3D cases on a curved carousel — the one you're on in the middle facing you, the others turned aside along the curve with their reflections on the floor. A brings the case forward and opens its window."
    // Update 344.
    com.shelf.launcher.data.HomeLayout.BLADES -> "Blades (2005): five overlapping blades — Spotlight, Games, Systems, Media, Settings. ◀ ▶ slide the next blade open; the Games blade lists the category with the game you're on in your game look beside it, its achievements under it. Its window is one more blade sliding in."
    com.shelf.launcher.data.HomeLayout.BUBBLES -> "Bubble home (2011): your games as glossy round bubbles in staggered rows, a page at a time. A unfolds the game's LiveArea — its art in layers, a big Start, its achievements and screenshots; B peels the page back. Folders show your consoles."
    com.shelf.launcher.data.HomeLayout.CAMERA -> "Pocket camera (1998): four shades of chunky pixels — the game you're on as a dithered photo in a viewfinder, the album of the games before and after either side; the shutter snaps as you move. ▲ ▼ switch the photo between cover, screenshot and artwork."
    com.shelf.launcher.data.HomeLayout.PANELS -> "Panel dashboard (2008): channels of angled panels — Spotlight, My games, Systems, Media, Settings — receding to the right, the one you're on big at the front; your profile stands beside them. ▲ ▼ change the channel, ◀ ▶ along."
    com.shelf.launcher.data.HomeLayout.MAGAZINE -> "Game magazine: each category an issue lying open on your desk, each game a two-page feature — its art and headline, its story, screenshots, a verdict and its achievements. ◀ ▶ turn the page, ▲ the contents page. Three editorial styles."
    com.shelf.launcher.data.HomeLayout.SHOP -> "Rental shop: a 1990s game rental store under a buzzing neon sign — each console a section of shelves, the games as real cases; the camera glides along the wall, ▲ on the top shelf opens the store map and A picks the case up to turn in your hand."
    com.shelf.launcher.data.HomeLayout.TERMINAL -> "Terminal: VOLTCAP OS on an old monitor — your games as a directory listing, a dithered preview of the one you're on and a command line typing out what A will do. Green, amber, white, a blue shell or four colours; light or full CRT effects."
    com.shelf.launcher.data.HomeLayout.CINEMA -> "Cinema: the game you're on as a big billboard — its art drifting closer, its logo, its story and a gameplay preview fading in — with rows of your collections below. A opens Cinema Premiere, the game's own page grown out of its tile."
    com.shelf.launcher.data.HomeLayout.ARCTIC -> "Arctic hub: a media-centre home — a navigation rail of your categories that folds open, the game's fanart behind its clear logo and info, widgets of your games below. A slides out the info drawer."
    com.shelf.launcher.data.HomeLayout.COVERDETAILS -> "Coverflow details: the game you're on as a big 3D retail box in its console's own case, its year, studio, genre and story beside it, and a shelf of closely packed upright spines along the bottom that glides as one row. ◀ ▶ browse, A opens the game."
    com.shelf.launcher.data.HomeLayout.ARTLIB -> "Artwork library: the game's art across the screen, a slim navigation rail (All games, Favourites, Recent, Search, Sort, Achievements, Settings), a glass list of the category's games under a steady highlight, and the game's logo, facts and a Play button. ▲ ▼ the list, ◀ the rail, ▶ Play."
    com.shelf.launcher.data.HomeLayout.MEMCARD -> "Memory card (2000): your games as small save icons floating on a grey memory-card screen — the category top left, the game you're on top right. PS2 games show their own save's 3D icon from your memory cards."
}

/**
 * Update 162: what a built-in preset sets besides the look settings — the game look's switches (as Settings › Game look
 * sets them), the layout's own options and its carousel. Called right after the store took its undo point, so Undo
 * puts all of it back too.
 */
internal fun applyPresetExtras(p: com.shelf.launcher.data.LayoutPreset, after: AppearanceSettings) {
    val f = com.shelf.launcher.data.Features
    p.look?.let { l ->
        val type = after.cardArtType
        f.squareTiles.value = l.tiles
        f.spineLook.value = l.spines
        f.cartsOnly.value = l.carts
        // (As the Game look picker does: the 3D models are switched only with the cartridges & discs — the finish also
        // dresses the carousels' 3D cases — and the case switches only with a case look.)
        // (Update 202: Cartridges & discs always draws on its Cartridge choice's finish — each console's real shell unless
        // your pack's or clear ones were picked — and the other looks never, as the R1 Look tile sets it; disc games keep
        // their disc unless the preset puts them on a cartridge.)
        val cartLook = type == com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC || type == com.shelf.launcher.data.CardArtType.DISC
        setModelsLook(cartLook)
        if (cartLook) { f.discCase.value = false; f.caseWithMedia.value = false }
        if (type == com.shelf.launcher.data.CardArtType.CASE || type == com.shelf.launcher.data.CardArtType.CASE_REAL) {
            f.discCase.value = l.discInCase
            f.discCase3d.value = l.disc3d
            f.caseWithMedia.value = l.leaning
        }
        // (The Grid's square tiles would hide every look but the covers.)
        if (type != com.shelf.launcher.data.CardArtType.COVER) f.gridTiles.value = false
    }
    if (p.features.isNotEmpty()) f.restore(p.features)
    val layout = p.layout
    val on = p.carousel
    if (layout != null && on != null) {
        val set = f.carouselLayouts.value
        if (on != (layout.name in set)) f.carouselLayouts.value = if (on) set + layout.name else set - layout.name
    }
    // 848: the Edit Home parts that come with it (never touching ones you placed yourself).
    if (p.builtIn && layout != null) com.shelf.launcher.data.PresetParts.apply(p.id, layout, p.parts)
}

/** Update 162: the game look's switches already as [l] says, for the card artwork [type]. */
private fun lookIsNow(type: com.shelf.launcher.data.CardArtType, l: com.shelf.launcher.data.PresetLook): Boolean {
    val f = com.shelf.launcher.data.Features
    return when (type) {
        com.shelf.launcher.data.CardArtType.COVER -> f.squareTiles.state.value == l.tiles && f.spineLook.state.value == l.spines
        // (Update 202: every cartridge look is on a 3D finish now, so [PresetLook.models] no longer tells two looks apart.)
        com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC -> f.cartsOnly.state.value == l.carts && f.modelFinish.state.value != ModelFinish.OFF
        com.shelf.launcher.data.CardArtType.CASE, com.shelf.launcher.data.CardArtType.CASE_REAL ->
            f.discCase.state.value == l.discInCase && f.discCase3d.state.value == l.disc3d && f.caseWithMedia.state.value == l.leaning
        else -> true
    }
}

/**
 * Update 162: the carousel view [p] leaves [layout] showing its games in, or null when it shows its own row / grid
 * (the preset's own carousel switch and view, else as they are now; the TV room's carousel is its Games choice).
 */
private fun presetCarousel(p: com.shelf.launcher.data.LayoutPreset, layout: com.shelf.launcher.data.HomeLayout): CarouselView? {
    val f = com.shelf.launcher.data.Features
    val on = if (layout == com.shelf.launcher.data.HomeLayout.TV)
        (p.features[f.tvRoomGames.key] ?: f.tvRoomGames.state.value.name) == TvRoom.Games.CAROUSEL.name
    else p.carousel ?: (layout.name in f.carouselLayouts.state.value)
    if (!on) return null
    val name = p.features[f.carouselView.key] ?: f.carouselView.state.value.name
    return CarouselView.values().firstOrNull { it.name == name }
}

/** One line saying what applying [p] changes, compared with your settings now. */
private fun presetChanges(
    p: com.shelf.launcher.data.LayoutPreset, now: AppearanceSettings, after: AppearanceSettings, theme: AppTheme
): String {
    val parts = mutableListOf<String>()
    parts += if (after.homeLayout != now.homeLayout) "Layout: ${after.homeLayout.label}" else "Keeps your layout (${now.homeLayout.label})"
    // Update 162: the game look by its full name (Tile, Cartridges, 3D models…), or that it stays as it is.
    val look = p.look
    when {
        look != null -> {
            if (after.cardArtType != now.cardArtType || !lookIsNow(after.cardArtType, look))
                // (Update 162 (review): "games as tiles", not "games as tile".)
                parts += "games as ${(look.label()?.let { if (it == "Tile") "Tiles" else it } ?: gameLookLabel(after.cardArtType)).replaceFirstChar { it.lowercase() }}"
        }
        after.cardArtType != now.cardArtType -> { parts += "games as ${gameLookLabel(after.cardArtType).lowercase()}" }
        p.builtIn -> { parts += "keeps your game look" }
    }
    if (after.cardSize != now.cardSize) parts += "${after.cardSize.label} cards"
    if (after.cardCorners != now.cardCorners) parts += "${after.cardCorners.label.lowercase()} corners"
    if (after.focusEffect != now.focusEffect) parts += "focus: ${after.focusEffect.label.lowercase()}"
    if (after.backgroundStyle != now.backgroundStyle) parts += "background: ${after.backgroundStyle.label.lowercase()}"
    if (after.density != now.density) parts += "${after.density.label.lowercase()} spacing"
    if (after.otherGamesLook != now.otherGamesLook) parts += "other games ${after.otherGamesLook.label.lowercase()}"
    if (after.focusedCardStyle != now.focusedCardStyle) parts += "game you're on: ${after.focusedCardStyle.label.lowercase()}"
    if (after.showLegend != now.showLegend) parts += if (after.showLegend) "button legend on" else "button legend off"
    if (after.showStatusBar != now.showStatusBar) parts += if (after.showStatusBar) "status bar on" else "status bar off"
    if (after.useSecondScreen != now.useSecondScreen) parts += if (after.useSecondScreen) "second screen on" else "second screen off"
    // Update 162: the carousel and the layout's own options.
    val f = com.shelf.launcher.data.Features
    val view = presetCarousel(p, after.homeLayout)
    if (view != null && (p.carousel == true || p.features.containsKey(f.tvRoomGames.key))) {
        parts += "carousel: ${view.label.lowercase()}"
    } else if (p.carousel == false && after.homeLayout.name in f.carouselLayouts.state.value) {
        parts += "carousel off"
    }
    val carouselKeys = setOf(f.carouselView.key, f.carouselEdge.key, f.carouselReflect.key, f.carouselStage.key)
    val opts = p.features.filterKeys { it !in carouselKeys }
    if (opts.isNotEmpty()) {
        val cur = f.snapshot { it !in opts }
        if (opts.any { (k, v) -> cur[k] != null && cur[k] != v }) parts += "${after.homeLayout.label} options"
    }
    // 848: the Edit Home parts it brings.
    if (p.builtIn && p.layout != null) {
        val yours = com.shelf.launcher.data.PresetParts.keepsYours(p.id, p.layout)
        if (yours) parts += "keeps the Edit Home parts you placed"
        else if (p.parts.isNotEmpty()) parts += "adds " + p.parts.joinToString(" and ") { HomeWidgets.label(it.part).lowercase() }
    }
    parts += p.theme?.let { if (it != theme) "theme: ${it.label}" else null } ?: "keeps your theme"
    return parts.joinToString(" · ")
}

/**
 * Puts a preset on. One that changes the home layout goes in two steps: first the layout alone (so the layout you leave keeps its own card look and
 * the new one brings in its own), then - once that has landed - the preset's values on top. Undo goes back to [before], the settings from before
 * the first step.
 */
internal class PresetApplier(private val store: LayoutPresetStore) {
    internal var appearance = AppearanceSettings()
    internal var theme = AppTheme.VOLTCAP
    internal var onAppearanceChange: (AppearanceSettings) -> Unit = {}
    internal var onSelectTheme: (AppTheme) -> Unit = {}
    internal var onDone: () -> Unit = {}
    private var pending by mutableStateOf<com.shelf.launcher.data.LayoutPreset?>(null)
    private var before: AppearanceSettings? = null
    private var pendingBack = -1 // (862: which of the suggested backgrounds, -1 none)

    val applying: Boolean get() = pending != null
    /** The one on its way. */
    val pendingId: String? get() = pending?.id

    fun push(r: Pair<AppearanceSettings, AppTheme?>) {
        r.second?.let { if (it != theme) onSelectTheme(it) }
        onAppearanceChange(r.first)
        onDone()
    }

    // (858: with its suggested background too, only when you pressed that button.)
    private fun withBack(p: com.shelf.launcher.data.LayoutPreset, r: Pair<AppearanceSettings, AppTheme?>, back: Int) =
        if (back >= 0) com.shelf.launcher.data.PresetBackgrounds.use(p.id, r.first, back) to r.second else r

    fun apply(p: com.shelf.launcher.data.LayoutPreset, back: Int = -1) {
        val target = p.apply(appearance).homeLayout
        if (target != appearance.homeLayout) {
            pending = p
            before = appearance
            pendingBack = back
            onAppearanceChange(appearance.copy(homeLayout = target))
        } else {
            // Update 162: the game look's switches, the layout's options and its carousel, after the undo point is taken.
            val r = store.apply(p, appearance, theme)
            applyPresetExtras(p, r.first)
            push(withBack(p, r, back))
        }
    }

    /** The second step, once the layout of [pending] is on. */
    internal fun land() {
        val p = pending ?: return
        if (p.apply(appearance).homeLayout != appearance.homeLayout) return
        val from = before ?: appearance
        pending = null
        before = null
        val r = store.apply(p, appearance, theme, from)
        applyPresetExtras(p, r.first)
        push(withBack(p, r, pendingBack))
    }
}

@Composable
internal fun rememberPresetApplier(
    store: LayoutPresetStore, appearance: AppearanceSettings, theme: AppTheme,
    onAppearanceChange: (AppearanceSettings) -> Unit, onSelectTheme: (AppTheme) -> Unit, onDone: () -> Unit = {}
): PresetApplier {
    val a = remember(store) { PresetApplier(store) }
    a.appearance = appearance; a.theme = theme; a.onAppearanceChange = onAppearanceChange; a.onSelectTheme = onSelectTheme; a.onDone = onDone
    androidx.compose.runtime.LaunchedEffect(appearance.homeLayout, a.pendingId) { a.land() }
    return a
}
