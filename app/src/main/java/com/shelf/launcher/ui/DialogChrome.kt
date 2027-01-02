package com.shelf.launcher.ui

import androidx.compose.material.icons.filled.Warning
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.onClick
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.ui.ScaledDialog as Dialog
import androidx.compose.ui.window.DialogProperties
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlinx.coroutines.launch

/**
 * Shared building blocks for every popup in the app, so a Settings card,
 * a connection row inside the RetroAchievements dialog, and a menu item in
 * the game options sheet all read as the same design language rather than
 * three different eras of the app.
 */

// ---- Interaction ----

/**
 * The real screen size in dp *as the app currently lays out*. Differs from
 * Configuration.screenWidthDp/HeightDp once the size setting (Compact /
 * Large) scales density, so anything sizing itself to the screen uses this.
 */
@Composable
internal fun screenSizeDp(): DpSize {
    com.shelf.launcher.Breadcrumbs.mark("screenSizeDp")
    // The window's real size: displayMetrics leaves out the navigation bar's room on many handhelds even
    // though Voltcap draws edge to edge (immersive) — things "centred" on it sat left of the middle.
    val window = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize
    val metrics = LocalContext.current.resources.displayMetrics
    return with(LocalDensity.current) {
        if (window.width > 0 && window.height > 0) DpSize(window.width.toDp(), window.height.toDp())
        else DpSize(metrics.widthPixels.toDp(), metrics.heightPixels.toDp())
    }
}

/**
 * Text/icon colour for anything sitting on the accent colour. Picks black or
 * white by the accent's brightness, so labels stay readable on every theme —
 * including Mono, whose accent is pure white.
 */
@Composable
internal fun onAccentColor(): Color =
    // (Update 240, #23: whichever of black / white contrasts more — the 0.5 brightness cut failed 4.5:1 on mid-tone accents.)
    ShelfTheme.accent.let { a -> if (com.shelf.launcher.ui.theme.contrastRatio(Color.White, a) >= com.shelf.launcher.ui.theme.contrastRatio(Color.Black, a)) Color.White else Color.Black }

/**
 * The D-pad focus outline: a light ring with a dark inner edge, so it shows
 * up on dark cards and on light (e.g. white accent) buttons alike. Drawn on
 * top of the content, so it never changes an element's size.
 */
@Composable
internal fun Modifier.focusRing(focused: Boolean, shape: Shape,
    /** 810 (D454): the control is filled with the accent - the Volt look's accent outline and glow would vanish into it, so it
     *  gets the two-tone ring (text colour outside, background inside) like every other look. */
    filled: Boolean = false): Modifier {
    com.shelf.launcher.Breadcrumbs.mark("focusRing")
    // Colours are read every time and there's a single return: drawing code
    // must never leave early (see the note in AppIcons.kt).
    val outer = ShelfTheme.colors.textPrimary
    val inner = ShelfTheme.colors.background
    // The Volt look: an accent outline with a soft glow (VoltUi.kt).
    val volt = VoltUi.on
    val accent = ShelfTheme.accent
    val glow = VoltUi.glow && !LocalLiteEffects.current
    val pixelFocus = VoltUi.pixel
    val crtFocus = com.shelf.launcher.data.Features.uiStyle.state.value == com.shelf.launcher.data.Features.UiStyle.CRT
    // (Update 467, QA only: the ring is how a window shows its controller focus — many windows keep it as a selected index,
    // not Compose focus — so the geometry gate reads "this one is focused" from the ring itself. Off without test hooks.)
    val base = if (focused && QaTrace.on) this.semantics { this[QaClip.Ring] = true } else this
    return if (!focused) base else if (EasySee.on) base.drawWithContent { drawContent(); easyRing(shape, outer, inner) } else if (volt && !filled) base.voltFocus(true, shape, accent, glow && !pixelFocus, pixelFocus, crtFocus) else base.drawWithContent {
        drawContent()
        val outerWidth = 2.5.dp.toPx()
        // Something can be focused while it's still (or again) zero-sized —
        // mid-animation, or collapsed. Insetting that gives a negative size,
        // which crashes, so the rings are only drawn when there's room.
        if (size.width > outerWidth * 2 && size.height > outerWidth * 2) {
            drawOutline(shape.createOutline(size, layoutDirection, this), outer, style = Stroke(outerWidth))
            inset(outerWidth) {
                drawOutline(shape.createOutline(size, layoutDirection, this), inner, style = Stroke(1.5.dp.toPx()))
            }
        }
    }
}

/**
 * clickable + a visible focus ring. With a gamepad, Material's focus state
 * layer is nearly invisible on a small screen, so the element being moved to
 * with the D-pad gets a solid outline instead. Touch taps are unaffected.
 */
@Composable
internal fun Modifier.shelfClickable(
    shape: Shape = uiRounded(12.dp),
    enabled: Boolean = true,
    /** 810 (D454): filled with the accent - see [focusRing]. */
    filled: Boolean = false,
    onClick: () -> Unit
): Modifier {
    com.shelf.launcher.Breadcrumbs.mark("shelfClickable")
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val sounds = LocalUiSounds.current
    LaunchedEffect(focused) { if (focused) sounds?.play(UiSound.MOVE) }
    return this
        .focusRing(focused, shape, filled)
        .clickable(
            interactionSource = source,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = {
                sounds?.play(UiSound.SELECT)
                onClick()
            }
        )
}

/** [shelfClickable] with a second action on hold (long press with a finger or the A button). */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun Modifier.shelfClickableLong(
    shape: Shape = uiRounded(12.dp),
    onLongClick: () -> Unit,
    onClick: () -> Unit
): Modifier {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val sounds = LocalUiSounds.current
    LaunchedEffect(focused) { if (focused) sounds?.play(UiSound.MOVE) }
    return this
        .focusRing(focused, shape)
        .combinedClickable(
            interactionSource = source,
            indication = LocalIndication.current,
            onLongClick = { sounds?.play(UiSound.OPEN); onLongClick() },
            onClick = { sounds?.play(UiSound.SELECT); onClick() }
        )
}

/**
 * Makes a read-only row reachable with the D-pad (with the same focus ring),
 * so long lists like achievements can be walked through and auto-scroll.
 */
@Composable
internal fun Modifier.shelfFocusable(shape: Shape = uiRounded(12.dp)): Modifier {
    com.shelf.launcher.Breadcrumbs.mark("shelfFocusable")
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val sounds = LocalUiSounds.current
    LaunchedEffect(focused) { if (focused) sounds?.play(UiSound.MOVE) }
    // (837, D626: like everything you can press, no stop while you touch the screen - a window opened by a tap put the focus on its first
    // read-only row and scrolled down to it: RetroAchievements opened on "Recently unlocked", past the account.)
    val modes = androidx.compose.ui.platform.LocalInputModeManager.current
    return this
        .focusRing(focused, shape)
        .focusProperties { canFocus = modes.inputMode != androidx.compose.ui.input.InputMode.Touch }
        .focusable(interactionSource = source)
}

/**
 * D-pad handling for a scrolling popup body: Up/Down moves to the next
 * selectable item when there is one, and simply scrolls when there isn't —
 * so text-only content below the last button is still reachable. Held keys
 * repeat.
 */
@Composable
internal fun Modifier.dpadScroll(scrollState: androidx.compose.foundation.ScrollState): Modifier {
    com.shelf.launcher.Breadcrumbs.mark("dpadScroll")
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    // (902: L2 / R2 five of those presses at once, in every window that scrolls.)
    return this.jumpKeys { step -> scrollState.animateScrollBy(step * scrollState.readStep()) }.onKeyEvent { event ->
        if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
        val direction = when (event.key) {
            Key.DirectionDown -> FocusDirection.Down
            Key.DirectionUp -> FocusDirection.Up
            else -> return@onKeyEvent false
        }
        if (!focusManager.moveFocus(direction)) {
            scope.launch {
                scrollState.animateScrollBy(if (direction == FocusDirection.Down) scrollState.readStep() else -scrollState.readStep())
            }
        }
        true
    }
}

/**
 * 838 (D692): how far one D-pad press moves a text you read: most of what you see at once, so the next lines follow on from the last ones.
 * A fixed number of pixels skipped lines in a small box and was only a line or two on a sharp screen.
 */
internal fun androidx.compose.foundation.ScrollState.readStep(): Float = if (viewportSize <= 0) 220f else (viewportSize * 0.65f).coerceAtLeast(24f)

/**
 * An invisible focus stop for pages with nothing to select (like Profile):
 * while it has focus, ▲ ▼ scroll [scrollState]; at the very end it lets the
 * press through, so focus can still move on (to Close, or back up).
 */
@Composable
internal fun ScrollStop(scrollState: androidx.compose.foundation.ScrollState) {
    val scope = rememberCoroutineScope()
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (event.key) {
                    Key.DirectionDown -> if (scrollState.value < scrollState.maxValue) {
                        scope.launch { scrollState.animateScrollBy(scrollState.readStep()) }
                        true
                    } else false
                    Key.DirectionUp -> if (scrollState.value > 0) {
                        scope.launch { scrollState.animateScrollBy(-scrollState.readStep()) }
                        true
                    } else false
                    else -> false
                }
            }
            .focusable()
    )
}

/**
 * Text input that doesn't grab focus by itself. Shown as a box until you
 * press A (or tap) on it; only then does it become a real text field and
 * open the keyboard. Without this, opening a popup whose first control is a
 * text field — or just moving past one with the D-pad — pops the keyboard.
 */
@Composable
internal fun ShelfTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    password: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: ImageVector = Icons.Filled.Edit,
    onSubmit: (() -> Unit)? = null
) {
    com.shelf.launcher.Breadcrumbs.mark("ShelfTextField")
    var editing by remember { mutableStateOf(false) }
    // Finishing with the keyboard's Done / B puts the focus back on the box;
    // otherwise the box is a brand-new node with no focus and the next D-pad
    // press would restart from the top of the dialog.
    var restoreFocus by remember { mutableStateOf(false) }
    val boxFocus = remember { FocusRequester() }
    val view = androidx.compose.ui.platform.LocalView.current

    if (!editing) {
        LaunchedEffect(Unit) {
            if (restoreFocus) {
                restoreFocus = false
                // (834, D601: opened by touch the window is still in touch mode, where the box takes no focus - nothing was lit after B or
                // the keyboard's tick, and Down started again from the top of the window.)
                if (view.isInTouchMode) runCatching { view.requestFocusFromTouch() }
                runCatching { boxFocus.requestFocus() }
            }
        }
        Row(
            modifier
                .fillMaxWidth()
                .clip(uiRounded(12.dp))
                .background(inkTint(0.05f))
                .border(1.dp, inkTint(0.15f), uiRounded(12.dp))
                .focusRequester(boxFocus)
                .shelfClickable { editing = true }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(leadingIcon, null, tint = ShelfTheme.textMuted, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(label, color = ShelfTheme.textMuted, fontSize = 11.sp)
                // 713a (rule 11): the typed value whole - readable size, then slide (was cut with an ellipsis).
                FullText(
                    when {
                        value.isBlank() -> "Press A to type"
                        password -> "•".repeat(value.length.coerceAtMost(16))
                        else -> value
                    },
                    color = if (value.isBlank()) ShelfTheme.textMuted else ShelfTheme.colors.textPrimary,
                    fontSize = 14.sp,
                    reserve = false
                )
            }
        }
    } else {
        val focusRequester = remember { FocusRequester() }
        var hadFocus by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
        TextInputActiveEffect(focusRequester)

        val finish = {
            restoreFocus = true
            editing = false
            onSubmit?.invoke()
            Unit
        }
        // (834, D602: the cursor behind what is already there - it stood before it, so new letters landed in front of the old name.)
        var typed by remember { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(value, androidx.compose.ui.text.TextRange(value.length))) }
        OutlinedTextField(
            value = if (typed.text == value) typed else typed.copy(text = value),
            onValueChange = { typed = it; if (it.text != value) onValueChange(it.text) },
            label = { Text(label) },
            singleLine = true,
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (password) KeyboardType.Password else keyboardType,
                imeAction = if (onSubmit != null) ImeAction.Search else ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { finish() }, onSearch = { finish() }),
            shape = uiRounded(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ShelfTheme.colors.textPrimary,
                unfocusedTextColor = ShelfTheme.colors.textPrimary,
                focusedBorderColor = ShelfTheme.accent,
                unfocusedBorderColor = inkTint(0.15f),
                focusedLabelColor = ShelfTheme.accent,
                unfocusedLabelColor = ShelfTheme.textMuted,
                cursorColor = ShelfTheme.accent
            ),
            modifier = modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                // B / Back on a controller folds the field back into its box.
                .onPreviewKeyEvent { event ->
                    if (event.key == Key.ButtonB || event.key == Key.Back) {
                        if (event.type == KeyEventType.KeyDown) { restoreFocus = true; editing = false }
                        true
                    } else false
                }
                // Leaving the field (D-pad away, Back) folds it back into a box.
                .onFocusChanged {
                    if (it.isFocused) hadFocus = true
                    else if (hadFocus) {
                        hadFocus = false
                        editing = false
                    }
                }
        )
    }
}

// ---- Scaffolds ----

/**
 * The standard single-pane popup: icon badge + title + subtitle header, a
 * scrollable card-based content area, and a footer row (defaults to a single
 * accent "Close" pill). Used for every dialog except Settings itself, which
 * needs a second (sidebar) column, and the compact game-options menu, which
 * uses [ShelfMenuDialog] instead.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun ShelfDialog(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    widthFraction: Float = 0.88f,
    maxContentHeightFraction: Float = 0.6f,
    footer: (@Composable RowScope.() -> Unit)? = null,
    // false → the body is a plain height-bounded Column (no verticalScroll) so it can host a lazy list.
    scrollable: Boolean = true,
    // Update 493 (Layout-aware windows, phase 1): true → the frame follows the home layout when that's switched on
    // (WindowLook). 844 (D632): every popup, as the menus and Settings do - Save sync and "No manual yet" stayed brown in Terminal.
    layoutAware: Boolean = true,
    /** 899 (AchBoard): the window's own first line instead of icon + title; it then takes the screen's height, its body the room between. */
    head: (@Composable () -> Unit)? = null,
    /** 899: keys that work from anywhere in the window (L1 / R1 ...), before what has the focus sees them. */
    onKeys: ((androidx.compose.ui.input.key.KeyEvent) -> Boolean)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    com.shelf.launcher.Breadcrumbs.mark("ShelfDialog")
    val winStyle = if (layoutAware) WindowLook.current() else WindowLook.Style.OWN
    val screen = screenSizeDp()
    val sounds = LocalUiSounds.current
    LaunchedEffect(Unit) { sounds?.play(UiSound.OPEN) }
    Dialog(
        onDismissRequest = {
            sounds?.play(UiSound.BACK)
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) { WithTestScale { // (682ax: QA only - a Dialog window provides its own density again; null in production -> as before)
        ImmersiveDialogWindow()
        // The popup is capped to the screen, and the body — not the header or
        // the buttons — is what shrinks and scrolls. Before, a tall popup on a
        // short landscape screen pushed the bottom-right buttons out of view.
        val pad = rememberPadStart() // (842, D713)
        Box(
            Modifier
                .then(pad.window)
                .fillMaxWidth(widthFraction)
                .then(if (head != null) Modifier.height(screen.height * 0.95f) else Modifier.heightIn(max = screen.height * 0.94f))
                .then(if (onKeys != null) Modifier.onPreviewKeyEvent { onKeys(it) } else Modifier)
                .then(if (!scrollable) Modifier.jumpKeys() else Modifier) // (902: a list of its own)
                .windowFrame(winStyle, uiRounded(WindowLook.corner(winStyle, if (com.shelf.launcher.data.Features.pixelUi.value) 0.dp else 24.dp, false, com.shelf.launcher.data.Features.pixelUi.value, if (layoutAware) WindowLook.layoutCorner() else null)))
        ) { WindowColors(winStyle) {
            Column(Modifier.fillMaxWidth()) {
                if (head != null) head() else DialogHeader(icon = icon, title = title, subtitle = subtitle, onDismiss = onDismiss)
                HeaderDivider()
                val bodyScroll = rememberScrollState()
                ClearOfFade(scrollable) { inside -> Column(
                    Modifier
                        .weight(1f, fill = head != null)
                        .then(pad.first)
                        .fillMaxWidth()
                        .then(if (head != null) Modifier else Modifier.heightIn(max = screen.height * maxContentHeightFraction.coerceAtLeast(0.7f)))
                        .then(if (scrollable) Modifier.dpadScroll(bodyScroll).sceneFadeEdges(bodyScroll, POPUP_FADE).verticalScroll(bodyScroll) else Modifier)
                        .then(if (head != null) Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp) else Modifier.padding(20.dp))
                ) { androidx.compose.runtime.CompositionLocalProvider(LocalPopupScroll provides PopupScroll(bodyScroll, androidx.compose.ui.platform.LocalView.current), LocalLeftOut provides null) { inside { content() } } } }
                // Wraps onto a second line (right-aligned) when the buttons don't fit side by side: on a narrow
                // screen the last ones used to be squeezed to nothing.
                androidx.compose.foundation.layout.FlowRow(
                    Modifier
                        .fillMaxWidth()
                        .then(if (head != null) Modifier.padding(horizontal = 16.dp, vertical = 9.dp) else Modifier.padding(horizontal = 20.dp, vertical = 16.dp)),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    if (footer != null) footer() else Chip("Close", onClick = onDismiss)
                }
            }
        } }
    } }
}

/**
 * A narrower, title-only popup for compact menus (the game options sheet):
 * no icon badge, just a bold title / muted subtitle and a vertical list of
 * [MenuRow]s. Width hugs its content instead of taking a screen fraction.
 */
@Composable
fun ShelfMenuDialog(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    icon: ImageVector? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    com.shelf.launcher.Breadcrumbs.mark("ShelfMenuDialog")
    // (843, D627: the menus - Sort games, a game's options, a collection ... - follow the home layout as Settings does when that's on)
    val winStyle = WindowLook.current()
    val square = com.shelf.launcher.data.Features.pixelUi.value
    val screen = screenSizeDp()
    val sounds = LocalUiSounds.current
    LaunchedEffect(Unit) { sounds?.play(UiSound.OPEN) }
    Dialog(
        onDismissRequest = {
            sounds?.play(UiSound.BACK)
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) { WithTestScale { // (682ax: QA only - a Dialog window provides its own density again; null in production -> as before)
        ImmersiveDialogWindow()
        // Same look as the Select menu: icon badge header, rows as cards.
        val pad = rememberPadStart() // (842, D713)
        Box(
            Modifier
                .then(pad.window)
                // (Update 514, RP Nova 640 × 480 dp: at 62 % of a narrow screen the sheet was 397 dp wide, the question's
                // explanation ran to six lines and "Not now" of "Download extra art?" sat below the sheet's edge, reachable
                // only by scrolling. Under 720 dp wide the sheet takes 80 % — fewer lines, every choice in view.)
                .fillMaxWidth(if (screen.width < 720.dp) 0.8f else 0.62f)
                .widthIn(min = 320.dp, max = 720.dp)
                // (Update 501, ARBOR GT78 960x640: header + a 66 %-high list ran past a short screen — "Not now" of
                // "Download extra art?" was cut off and couldn't be reached. The whole sheet now fits the screen and the
                // list gives up the room, scrolling, as the D-pad walks it.)
                .heightIn(max = screen.height * MENU_SHEET_MAX_H)
                .windowFrame(winStyle, uiRounded(WindowLook.corner(winStyle, if (square) 0.dp else 24.dp, false, square, WindowLook.layoutCorner())))
        ) { WindowColors(winStyle) {
            Column {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = if (screen.height <= 480.dp) 12.dp else 20.dp), // (514: 480 dp high — the Nova — is short too)
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (icon != null) {
                        IconBadge(icon, size = 44.dp)
                        Spacer(Modifier.width(14.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        // 713a (rule 11): the menu's title whole - 2 lines, readable size, then slide.
                        FullText(
                            title, color = ShelfTheme.colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                            maxLines = 2, reserve = false
                        )
                        if (subtitle != null) {
                            Spacer(Modifier.height(2.dp))
                            RowSubtitle(subtitle, 13.sp, 17.sp)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    CloseButton(onDismiss)
                }
                HeaderDivider()
                val menuScroll = rememberScrollState()
                ClearOfFade { inside -> Column(
                    Modifier
                        .weight(1f, fill = false)
                        .then(pad.first)
                        .heightIn(max = screen.height * 0.66f)
                        .dpadScroll(menuScroll)
                        .sceneFadeEdges(menuScroll, POPUP_FADE)
                        .verticalScroll(menuScroll)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) { androidx.compose.runtime.CompositionLocalProvider(LocalPopupScroll provides PopupScroll(menuScroll, androidx.compose.ui.platform.LocalView.current), LocalLeftOut provides null) { inside { content() } } } }
            }
        } }
    } }
}

@Composable
private fun DialogHeader(icon: ImageVector, title: String, subtitle: String?, onDismiss: () -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("DialogHeader")
    // Short landscape screens need the room for content, not header padding.
    val compact = screenSizeDp().height < 480.dp
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = if (compact) 12.dp else 20.dp),
        verticalAlignment = Alignment.Top
    ) {
        IconBadge(icon, size = 40.dp)
        Spacer(Modifier.width(14.dp))
        // (940: a title on its own stands beside the middle of its picture, not at the picture's top)
        Column(Modifier.weight(1f).heightIn(min = 40.dp), verticalArrangement = Arrangement.Center) {
            Text(title, color = ShelfTheme.colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = headingFont())
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = ShelfTheme.textMuted, fontSize = 13.sp, lineHeight = 17.sp)
            }
        }
        Spacer(Modifier.width(12.dp))
        CloseButton(onDismiss)
    }
}

/**
 * 767a (P12, TalkBack labels): a control that reacts only to raw taps (pointerInput / detectTapGestures) and shows only an
 * icon had no name, no role and no click action, so TalkBack read nothing and could not press it. This gives it all three;
 * touch, controller focus and the look are unchanged.
 */
internal fun Modifier.tapButtonSemantics(label: String, action: () -> Unit): Modifier =
    this.semantics {
        contentDescription = label
        role = androidx.compose.ui.semantics.Role.Button
        onClick(label = label) { action(); true }
    }

@Composable
internal fun CloseButton(onClick: () -> Unit, size: Dp = 36.dp) {
    com.shelf.launcher.Breadcrumbs.mark("CloseButton")
    RoundKey(Icons.Filled.Close, "Close", onClick, size) // (QA pass 3: named — screen readers and the controller walk said nothing)
}

/** 940: a round button that is only a picture ([label] says its name to screen readers). */
@Composable
internal fun RoundKey(icon: ImageVector, label: String, onClick: () -> Unit, size: Dp = 36.dp) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(inkTint(0.06f))
            .border(1.dp, inkTint(0.12f), CircleShape)
            .shelfClickable(CircleShape) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, label, tint = ShelfTheme.textMuted, modifier = Modifier.size(size * 0.5f))
    }
}

/** Under a popup's header: the voltage line in the Volt look, a hairline in the classic one. */
@Composable
internal fun HeaderDivider() {
    if (VoltUi.on) VoltageLine(Modifier.fillMaxWidth()) else ThinDivider()
}

@Composable
internal fun ThinDivider() {
    com.shelf.launcher.Breadcrumbs.mark("ThinDivider")
    Box(Modifier.fillMaxWidth().height(1.dp).background(inkTint(0.08f)))
}

// ---- Cards & rows ----

@Composable
internal fun IconBadge(icon: ImageVector, size: Dp = 38.dp, tint: Color? = null) {
    com.shelf.launcher.Breadcrumbs.mark("IconBadge")
    // One look everywhere (Ds): the accent on a faint accent plate; red only for destructive actions.
    val c = tint ?: iconAccent(icon) ?: ShelfTheme.accent
    val shape = uiRounded(com.shelf.launcher.ui.theme.Ds.rMedium)
    Box(
        Modifier
            .size(size)
            .clip(shape)
            .background(c.copy(alpha = com.shelf.launcher.ui.theme.Ds.accentFill))
            .border(1.dp, c.copy(alpha = 0.28f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = c, modifier = Modifier.size(size / 2))
    }
}

/**
 * The colour for an action's icon: null (= the theme accent) for everything except destructive actions.
 */
internal fun iconAccent(icon: ImageVector): Color? {
    // Design rule (Ds): icons follow the theme accent everywhere. Only destructive actions get their
    // own (red) colour, because there the colour carries meaning.
    val n = icon.name.substringAfter('.').lowercase()
    return if (listOf("delete", "removecircle", "block", "deleteforever").any { n.contains(it) }) com.shelf.launcher.ui.theme.Ds.danger else null
}

@Composable
internal fun StatusDot(active: Boolean, size: Dp = 8.dp) {
    com.shelf.launcher.Breadcrumbs.mark("StatusDot")
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (active) com.shelf.launcher.ui.theme.Ds.success else com.shelf.launcher.ui.theme.Ds.danger)
    )
}

/** The base rounded card everything in a content pane sits in. */
@Composable
internal fun ShelfCard(content: @Composable ColumnScope.() -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("ShelfCard")
    Column(
        Modifier
            .fillMaxWidth()
            .voltSurface(uiRounded(16.dp))
            .padding(com.shelf.launcher.ui.theme.Ds.gap(16f)),
        content = content
    )
}

/**
 * 844 (D632): the frame of a popup that is one card: the window of the home layout it opens over, as Settings and the game windows have it.
 * Without one (the switch off, a layout without a look of its own) exactly [ShelfCard].
 */
@Composable
internal fun PopupCard(content: @Composable ColumnScope.() -> Unit) {
    val style = WindowLook.current()
    if (style == WindowLook.Style.OWN) { ShelfCard(content); return }
    com.shelf.launcher.Breadcrumbs.mark("PopupCard")
    val square = com.shelf.launcher.data.Features.pixelUi.value
    val shape = uiRounded(WindowLook.corner(style, if (square) 0.dp else 16.dp, true, square, WindowLook.layoutCorner()))
    WindowColors(style) { Column(Modifier.fillMaxWidth().windowFrame(style, shape).padding(com.shelf.launcher.ui.theme.Ds.gap(16f)), content = content) }
}

@Composable
internal fun ActionCard(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    com.shelf.launcher.Breadcrumbs.mark("ActionCard")
    Row(
        modifier
            .fillMaxWidth()
            .then(jumpAnchor(title)) // (841, D704: the search lands on it - "ROM folders" lit the side list's first entry)
            .voltSurface(uiRounded(16.dp))
            .shelfClickable(uiRounded(16.dp)) { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(icon)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            RowSubtitle(subtitle, 12.sp, 16.sp)
        }
    }
}

@Composable
internal fun ConnectionCard(name: String, subtitle: String, connected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    com.shelf.launcher.Breadcrumbs.mark("ConnectionCard")
    Row(
        modifier
            .fillMaxWidth()
            .then(jumpAnchor(name)) // (841, D704)
            .voltSurface(uiRounded(16.dp))
            .shelfClickable(uiRounded(16.dp)) { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // (921: what the account is for, its state as the dot on it - the dot alone was all a card had.)
        Box {
            IconBadge(accountIcon(name), size = 36.dp)
            Box(Modifier.align(Alignment.BottomEnd)) { StatusDot(connected, 9.dp) }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            // (841, D710: 'RetroAchievement / s' at the largest text size - the name gives a step before a word breaks)
            WholeWordsText(name, color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            RowSubtitle(subtitle, 12.sp, 16.sp)
        }
        Spacer(Modifier.width(10.dp)) // (827: a long line ran right up to the button)
        Chip(if (connected) "Connected" else "Set up", accent = !connected, onClick = onClick)
    }
}

/** A compact, full-bleed row for menus (game options, category lists) —
 * icon, title, optional subtitle. [destructive] tints it toward red for
 * things like "Remove" or "Hide". */
/**
 * 682bb (owner review of the v0.7.0 preview - Categories / Collections at x1.3: a wrapped description's lines stood far apart). A
 * row's muted second line set only its font size and so kept the theme's 24 sp line height - at x1.3 its wrapped lines were
 * ~31 sp apart for a ~16 sp text. Its lines are now [lineHeight] apart (the SwitchRow's 16 sp for 12 sp text). The theme's styles
 * are trimmed (676v, Trim.Both), so a description on one line is as tall as its letters either way - no single-line row moves.
 */
@Composable
internal fun RowSubtitle(text: String, fontSize: androidx.compose.ui.unit.TextUnit, lineHeight: androidx.compose.ui.unit.TextUnit) =
    Text(text, color = ShelfTheme.textMuted, fontSize = fontSize, lineHeight = lineHeight)

@Composable
internal fun MenuRow(icon: ImageVector, title: String, subtitle: String? = null, destructive: Boolean = false, focusFirst: Boolean = false,
    /** 820: the icon in a state's colour (the BIOS Manager's ready / missing). */ tint: Color? = null,
    /** 921: the one that is on now: a tick at its end. */ chosen: Boolean = false, onClick: () -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("MenuRow")
    val red = Color(0xFFB5583C)
    val shape = uiRounded(16.dp)
    // A card, like the rows in the Select menu.
    Row(
        Modifier
            .fillMaxWidth()
            .then(jumpAnchor(title)) // (841, D704)
            .then(if (focusFirst) Modifier.initialFocus() else Modifier)
            .voltSurface(shape)
            .shelfClickable(shape) { onClick() }
            .padding(horizontal = 14.dp, vertical = com.shelf.launcher.ui.theme.Ds.gap(12f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (destructive) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(uiRounded(12.dp))
                    .background(red.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = red, modifier = Modifier.size(19.dp)) }
        } else {
            if (tint != null) Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) { Icon(icon, null, tint = tint, modifier = Modifier.size(24.dp)) } else IconBadge(icon)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = if (destructive) red else ShelfTheme.colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (subtitle != null) {
                RowSubtitle(subtitle, 12.sp, 16.sp)
            }
        }
        if (chosen) { Spacer(Modifier.width(10.dp)); Icon(androidx.compose.material.icons.Icons.Filled.Check, "On", tint = ShelfTheme.accent, modifier = Modifier.size(22.dp)) }
    }
}

@Composable
internal fun SwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    com.shelf.launcher.Breadcrumbs.mark("SwitchRow")
    // The whole row is the button (A toggles it), with the usual focus ring —
    // the switch itself is just the indicator.
    val shape = uiRounded(16.dp)
    Row(
        modifier
            .then(jumpAnchor(title))
            .fillMaxWidth()
            .voltSurface(shape)
            .shelfClickable(shape) { onChange(!checked) }
            .padding(horizontal = 16.dp, vertical = com.shelf.launcher.ui.theme.Ds.gap(14f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(icon, size = 34.dp)
        Spacer(Modifier.width(12.dp))
        // (838: on a narrow screen with large text the description ran in a column of three words a line between the icon and the
        // switch - it takes the row's whole width under both there.)
        val tight = narrowForText()
        Column(Modifier.weight(1f)) {
            if (tight) Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                RowSwitch(checked)
            } else Text(title, color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (tight) Spacer(Modifier.height(4.dp))
            Text(settingWords(subtitle), color = ShelfTheme.textMuted, fontSize = 12.sp, lineHeight = 16.sp) // (947: one sentence in Settings)
        }
        if (!tight) {
            Spacer(Modifier.width(10.dp))
            RowSwitch(checked)
        }
    }
}

/** The switch of a [SwitchRow]: only the indicator, the row is the button. */
@Composable
private fun RowSwitch(checked: Boolean) {
    if (VoltUi.on) VoltSwitch(checked)
    else androidx.compose.material3.Switch(
        checked = checked,
        onCheckedChange = null,
        colors = androidx.compose.material3.SwitchDefaults.colors(
            checkedThumbColor = onAccentColor(),
            checkedTrackColor = ShelfTheme.accent
        )
    )
}

/** 838: how wide the screen is in letters - its dp divided by the text size - below which a label and its buttons don't share a line. */
internal const val NARROW_TEXT_DP = 540f

/** 838 (pure): [widthPx] at [density] with text at [fontScale] is narrow for text ([NARROW_TEXT_DP]). */
internal fun isNarrowForText(widthPx: Int, density: Float, fontScale: Float): Boolean =
    widthPx > 0 && density > 0f && widthPx / density / fontScale.coerceAtLeast(1f) < NARROW_TEXT_DP

/** 838: this screen is narrow for the text size in use (a 640 dp handheld at 130 %, a phone held upright). */
@Composable
internal fun narrowForText(): Boolean {
    val d = androidx.compose.ui.platform.LocalDensity.current
    val px = androidx.compose.ui.platform.LocalContext.current.resources.displayMetrics.widthPixels
    return isNarrowForText(px, d.density, d.fontScale)
}

/** 838: a setting's name with its buttons at the end of the line; on a narrow screen ([narrowForText]) the buttons under it. */
@Composable
internal fun LabelWithActions(modifier: Modifier = Modifier, label: @Composable () -> Unit, actions: @Composable () -> Unit) {
    if (narrowForText()) Column(modifier.fillMaxWidth()) {
        label()
        Spacer(Modifier.height(4.dp))
        ChipFlow { actions() }
    } else Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { label() }
        Spacer(Modifier.width(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { actions() }
    }
}

/** Small accent heading that groups related settings. */
@Composable
internal fun SettingsHeading(text: String) {
    // (841, D704: a heading is a place the search goes to, as SectionLabel is)
    if (text == LocalPageTitle.current) { Spacer(jumpAnchor(text)); return } // (827: the page's own title already says it)
    if (VoltUi.on) {
        VoltHeading(text, jumpAnchor(text).padding(start = 4.dp, top = com.shelf.launcher.ui.theme.Ds.gap(18f), bottom = com.shelf.launcher.ui.theme.Ds.gap(8f)))
        return
    }
    Text(
        text.uppercase(),
        color = ShelfTheme.accent,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
        fontFamily = headingFont(),
        modifier = jumpAnchor(text).padding(start = 4.dp, top = com.shelf.launcher.ui.theme.Ds.gap(18f), bottom = com.shelf.launcher.ui.theme.Ds.gap(8f))
    )
}

/** Collects the cards for [SettingsGrid]. */
internal class SettingsGridScope {
    val items = mutableListOf<Pair<String?, @Composable (Modifier) -> Unit>>()
    fun item(content: @Composable (Modifier) -> Unit) {
        items += null to content
    }
    /** 900: one few people need, called [name]: here with all settings, else named at the page's foot (SettingsLevel). */
    fun more(name: String, content: @Composable (Modifier) -> Unit) {
        items += name to content
    }
}

/**
 * Lays settings cards out two per row when there's room (landscape), one per
 * row otherwise. Cards in a row share the same height. Each item gets the
 * modifier to apply to its card.
 */
@Composable
internal fun SettingsGrid(
    /** From this width on (dp at normal text) two cards stand side by side. */
    twoFrom: Float = 700f,
    build: SettingsGridScope.() -> Unit
) {
    val items = SettingsGridScope().apply(build).items.filter { (name, _) -> name == null || settingShows(name) }.map { it.second }
    if (items.isEmpty()) return
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
        // (838: two columns only while a line in each still holds a sentence - at 130 % text on an 850 dp screen it held three words.)
        // (854: and side by side only on a big screen: on every handheld a switch beside another had 120 - 160 dp for its words, up to nine lines of
        // three words; one under the other they are two or three whole lines and the page isn't longer.)
        val columns = if (maxWidth.value / androidx.compose.ui.platform.LocalDensity.current.fontScale >= twoFrom) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(com.shelf.launcher.ui.theme.Ds.gap(10f))) {
            items.chunked(columns).forEach { row ->
                // Cards side by side get the same height: each is at least as tall as the tallest one
                // asks for (intrinsic height), but never shorter than it really needs — wrapping chip
                // rows can under-report, and cutting a card off is worse than a small mismatch.
                androidx.compose.ui.layout.Layout(
                    content = { row.forEach { item -> item(Modifier) } },
                    modifier = Modifier.fillMaxWidth()
                ) { measurables, constraints ->
                    val gap = 10.dp.roundToPx()
                    // (827: a card alone in its row takes the whole width - it was half a row beside an empty half.)
                    val w = ((constraints.maxWidth - gap * (row.size - 1)) / row.size).coerceAtLeast(0)
                    val wanted = measurables.maxOfOrNull { m -> runCatching { m.maxIntrinsicHeight(w) }.getOrDefault(0) } ?: 0
                    val placeables = measurables.map { m ->
                        m.measure(androidx.compose.ui.unit.Constraints(minWidth = w, maxWidth = w, minHeight = wanted))
                    }
                    val h = placeables.maxOfOrNull { it.height } ?: 0
                    layout(constraints.maxWidth, h) {
                        placeables.forEachIndexed { i, p -> p.place(i * (w + gap), 0) }
                    }
                }
            }
        }
    }
}

@Composable
internal fun RadioLine(label: String, selected: Boolean, blurb: String? = null, icon: ImageVector? = null, onClick: () -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("RadioLine")
    Row(
        Modifier
            .fillMaxWidth()
            .clip(uiRounded(10.dp))
            .shelfClickable(uiRounded(10.dp)) { onClick() }
            .padding(horizontal = 6.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(16.dp)
                .clip(CircleShape)
                .border(1.5.dp, if (selected) ShelfTheme.accent else ShelfTheme.textMuted, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(ShelfTheme.accent))
            }
        }
        Spacer(Modifier.width(10.dp))
        if (icon != null) { Icon(icon, null, tint = if (selected) ShelfTheme.accent else ShelfTheme.textMuted, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(10.dp)) }
        Column {
            Text(label, color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            if (blurb != null) {
                RowSubtitle(blurb, 11.sp, 15.sp)
            }
        }
    }
}

/** A pill button. [accent] fills it with the theme accent (the default,
 * for primary actions); otherwise it's a quiet translucent chip. */
@Composable
internal fun Chip(label: String, accent: Boolean = true, enabled: Boolean = true, modifier: Modifier = Modifier,
    /** 921: a small picture before the words. */ icon: ImageVector? = null, onClick: () -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("Chip")
    val volt = VoltUi.on
    Box(
        modifier
            .chipLineNav() // (812, D455: inside a ChipFlow, LEFT / RIGHT stay on the chip's own line)
            .clip(uiRounded(50))
            .background(
                when {
                    !enabled -> androidx.compose.ui.graphics.SolidColor(inkTint(0.05f))
                    accent && volt -> voltFill()
                    accent -> androidx.compose.ui.graphics.SolidColor(ShelfTheme.accent)
                    else -> androidx.compose.ui.graphics.SolidColor(inkTint(if (volt) 0.06f else 0.08f))
                }
            )
            .then(if (volt && !accent && enabled) Modifier.border(1.dp, VoltUi.hairline, uiRounded(50)) else Modifier)
            // (810, D454 - KONKR on 806: on an accent chip the Volt focus was the accent on the accent - the D-pad's place unseen)
            .shelfClickable(uiRounded(50), enabled = enabled, filled = accent && enabled) { onClick() }
            .padding(start = if (icon != null) 12.dp else 16.dp, end = 16.dp, top = 9.dp, bottom = 9.dp)
    ) { Row(verticalAlignment = Alignment.CenterVertically) {
        val ink = when {
            !enabled -> ShelfTheme.textMuted
            accent -> onAccentColor()
            else -> ShelfTheme.colors.textPrimary
        }
        if (icon != null) { Icon(icon, null, tint = if (accent || !enabled) ink else ShelfTheme.accent, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(7.dp)) }
        // 713a (rule 11): a chip's label whole - readable size, then slide when its row leaves too little room.
        FullText(
            label,
            color = ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            // (827: every chip as tall as the next - a ✓, ★ or ▶ comes from another font, whose taller line made that chip
            // stand 4 dp higher than its neighbours and the row under it start lower.)
            lineHeight = 17.sp,
            style = androidx.compose.material3.LocalTextStyle.current.copy(lineHeightStyle = CHIP_LINE),
            reserve = false
        )
    } }
}

/** 827: exactly one line height whatever font a glyph falls back to, the letters in its middle ([Chip]). */
private val CHIP_LINE = androidx.compose.ui.text.style.LineHeightStyle(
    androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center, androidx.compose.ui.text.style.LineHeightStyle.Trim.None,
    androidx.compose.ui.text.style.LineHeightStyle.Mode.Fixed
)

/**
 * A row of chips that wraps onto a second (third…) line instead of scrolling
 * sideways, so every option is visible and one D-pad press away.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun ChipFlow(
    modifier: Modifier = Modifier,
    /** Update 274: the chips centred in their row (a popup's own buttons). */
    center: Boolean = false,
    /** 842 (D714): something lies to the right of the chips (the shells beside their filters): RIGHT at a line's end goes on to it. */
    rightOut: Boolean = false,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        // (810, D455 - KONKR on 806, Settings card 'Status bar 2.0 on <layout>': RIGHT on a row's last chip left the card for the
        // Settings tabs, in the two-column grid for the other column. The flow is the whole width - nothing lies to its right:
        // RIGHT stays on the last chip. LEFT, UP and DOWN move on as before.)
        // (812, D455 - KONKR on 810: the cancel never held - after focusGroup() the properties applied to the chips, which never
        // 'exit'; before it they are the group's own (SettingsFocus812RoboTest reproduced RIGHT -> 'Date next to the clock').)
        modifier = modifier.fillMaxWidth().focusProperties {
            onExit = { if (!rightOut && requestedFocusDirection == androidx.compose.ui.focus.FocusDirection.Right) cancelFocusChange() }
        }.focusGroup(),
        horizontalArrangement = if (center) Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally) else Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // (812, D455 - a wrapped row: RIGHT on the second line's last chip went up-right to the first line ('Hidden' -> 'Always'). The
        // flow's chips know their lines (ChipLines): LEFT / RIGHT move along the line; RIGHT at a line's end stays; LEFT at its start
        // moves on as before; UP / DOWN unchanged.)
        val lines = remember(rightOut) { ChipLines(rightOut) }
        androidx.compose.runtime.CompositionLocalProvider(LocalChipLines provides lines) { content() }
    }
}

/** 812 (D455): the chips of one [ChipFlow] and where each sits, so LEFT / RIGHT keep to a chip's own line. */
internal class ChipLines(val rightOut: Boolean = false) {
    private val at = LinkedHashMap<androidx.compose.ui.focus.FocusRequester, androidx.compose.ui.geometry.Offset>()
    fun place(r: androidx.compose.ui.focus.FocusRequester, o: androidx.compose.ui.geometry.Offset) { at[r] = o }
    fun gone(r: androidx.compose.ui.focus.FocusRequester) { at.remove(r) }
    /** The next chip on [r]'s line in [dir] (+1 right, -1 left), or null at the line's end. */
    fun next(r: androidx.compose.ui.focus.FocusRequester, dir: Int): androidx.compose.ui.focus.FocusRequester? {
        val me = at[r] ?: return null
        return chipLineNext(at.entries.map { it.key to it.value }, me, dir)
    }
}

/** 812 (pure, D455): among [chips] (each with its top-left), the nearest one on [me]'s line (tops within 4 px) in [dir]. */
internal fun <K> chipLineNext(chips: List<Pair<K, androidx.compose.ui.geometry.Offset>>, me: androidx.compose.ui.geometry.Offset, dir: Int): K? =
    chips.filter { (_, o) -> kotlin.math.abs(o.y - me.y) <= 4f && (if (dir > 0) o.x > me.x + 0.5f else o.x < me.x - 0.5f) }
        .minByOrNull { (_, o) -> kotlin.math.abs(o.x - me.x) }?.first

internal val LocalChipLines = androidx.compose.runtime.compositionLocalOf<ChipLines?> { null }

/** 812 (D455): a chip inside a [ChipFlow] moves LEFT / RIGHT along its own line; RIGHT at the line's end stays. Elsewhere nothing. */
@Composable
private fun Modifier.chipLineNav(): Modifier {
    val lines = LocalChipLines.current ?: return this
    val me = remember { androidx.compose.ui.focus.FocusRequester() }
    androidx.compose.runtime.DisposableEffect(lines) { onDispose { lines.gone(me) } }
    return this
        .onGloballyPositioned { lines.place(me, it.positionInRoot()) }
        .focusRequester(me)
        .focusProperties {
            right = lines.next(me, 1) ?: if (lines.rightOut) androidx.compose.ui.focus.FocusRequester.Default else androidx.compose.ui.focus.FocusRequester.Cancel
            lines.next(me, -1)?.let { left = it }
        }
}

/** 827: the name of the settings page or group whose content this is - a label that only says it again is left out. */
internal val LocalPageTitle = androidx.compose.runtime.compositionLocalOf<String?> { null }

/** 827: the room between two things in a settings card (scaled by Spacing, like [Ds.gap]). */
@Composable
internal fun FormGap(dp: Float) = Spacer(Modifier.height(com.shelf.launcher.ui.theme.Ds.gap(dp)))

/**
 * 827: the name of one choice inside a settings card (over its chips). One look for all of them - half were small grey letters like
 * the explanations under the chips, half bold white. Left out where it repeats the page's or group's own name.
 */
@Composable
internal fun ChoiceLabel(text: String, bottom: androidx.compose.ui.unit.Dp = 0.dp) {
    if (text.equals(LocalPageTitle.current, ignoreCase = true)) { Spacer(jumpAnchor(text)); return }
    Text(text, color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold,
        modifier = jumpAnchor(text).padding(top = 4.dp, bottom = bottom))
}

@Composable
internal fun SectionLabel(text: String) {
    com.shelf.launcher.Breadcrumbs.mark("SectionLabel")
    // (827: the page's name again right under it - the place stays, for a search that jumps here.)
    if (text.equals(LocalPageTitle.current, ignoreCase = true)) { Spacer(jumpAnchor(text)); return }
    Text(
        text,
        color = ShelfTheme.colors.textPrimary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = headingFont(),
        modifier = jumpAnchor(text).padding(top = 3.dp, bottom = 6.dp)
    )
}

/**
 * The font for headings (dialog titles, section labels, settings headings): the 32-bit type with the 32-bit
 * console style even when the rest stays normal ("where it fits"), else whatever the interface uses.
 */
@Composable
internal fun headingFont(): androidx.compose.ui.text.font.FontFamily? =
    androidx.compose.material3.MaterialTheme.typography.titleMedium.fontFamily

@Composable
internal fun MutedNote(text: String) {
    com.shelf.launcher.Breadcrumbs.mark("MutedNote")
    // (827: a little room above - an explanation sat against the chips it explains.)
    Text(settingWords(text), color = ShelfTheme.textMuted, fontSize = 12.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 3.dp))
}

/**
 * 940: a small picture and the words it belongs to, in the words' own colour. The coloured emoji that stood there before came from the
 * phone's own font - another look on every handheld, and nothing like the rest of Voltcap. Without an [icon] only the words.
 */
@Composable
internal fun IconWords(
    icon: ImageVector?, text: String, color: Color, size: androidx.compose.ui.unit.TextUnit, weight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier, maxLines: Int = 1, tint: Color = color
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(with(androidx.compose.ui.platform.LocalDensity.current) { (size * 1.2f).toDp() }))
            Spacer(Modifier.width(5.dp))
        }
        FullText(text, color = color, fontSize = size, fontWeight = weight, maxLines = maxLines, reserve = false, modifier = Modifier.weight(1f, fill = false))
    }
}

/** 940: a [MutedNote] that warns: the same small writing after the amber sign the achievements use. */
@Composable
internal fun WarnNote(text: String) {
    Row(Modifier.padding(top = 3.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Filled.Warning, null, tint = ShelfTheme.warning, modifier = Modifier.padding(top = 1.dp).size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = ShelfTheme.textMuted, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

/** 928 (pure): a long explanation as its first sentence and the rest; the rest is null when it is short enough to stand there whole. */
internal fun splitNote(text: String): Pair<String, String?> {
    if (text.length <= 220 || '\n' in text) return text to null
    var at = text.indexOf(". ", 30)
    if (at > 240) at = -1
    if (at < 0) return text to null
    val rest = text.substring(at + 2).trim()
    return if (rest.length < 80) text to null else text.substring(0, at + 1) to rest
}

/**
 * 928 (owner: "not too much blandness"): a page began with a grey paragraph of six to ten lines. What it is stands there, and a small
 * More opens the rest (how it is played, what goes with what) right under it.
 */
@Composable
internal fun LongNote(text: String) {
    val (first, rest) = remember(text) { splitNote(text) }
    if (rest == null || fewWords()) MutedNote(text) // (947: the page's foot opens the whole words there)
    else {
        var open by androidx.compose.runtime.saveable.rememberSaveable(first) { mutableStateOf(false) }
        Column {
            MutedNote(if (open) "$first $rest" else first)
            Row(
                Modifier.padding(top = 4.dp).heightIn(min = 28.dp).shelfClickable(uiRounded(14.dp)) { open = !open }.padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (open) "Less" else "More", color = ShelfTheme.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(4.dp))
                Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = ShelfTheme.accent, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/**
 * What a list says when there is nothing in it. 855: with an [icon] (a window that holds nothing else) it stands in the middle under
 * the icon in a soft disc, instead of one small line lost in the corner of an empty window; without one, the plain line it was.
 */
@Composable
internal fun EmptyState(text: String, icon: ImageVector? = null,
    /** 921: what to press to change that (a [SettingsGoChip], a chip), under the words. */ action: (@Composable () -> Unit)? = null) {
    com.shelf.launcher.Breadcrumbs.mark("EmptyState")
    if (icon != null) {
        Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(52.dp).clip(androidx.compose.foundation.shape.CircleShape).background(ShelfTheme.accent.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = ShelfTheme.accent, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(text, color = ShelfTheme.colors.textPrimary.copy(alpha = 0.86f), fontSize = 14.sp, lineHeight = 19.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.widthIn(max = 420.dp))
            action?.invoke()
        }
        return
    }
    Text(
        text,
        color = ShelfTheme.textMuted,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        modifier = Modifier.padding(vertical = 10.dp)
    )
}


/** 919: how deep a popup's edge fades where its content goes on (it ended in a hard line above the buttons). */
internal val POPUP_FADE = 16.dp

/** 919: what the D-pad reaches in a popup stops clear of that fade - a lit button half in it would look switched off. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun ClearOfFade(on: Boolean = true, body: @Composable (inside: @Composable (@Composable () -> Unit) -> Unit) -> Unit) {
    val outer = androidx.compose.foundation.gestures.LocalBringIntoViewSpec.current
    val edge = with(androidx.compose.ui.platform.LocalDensity.current) { POPUP_FADE.toPx() }
    val spec = remember(outer, edge, on) {
        if (!on) outer else object : androidx.compose.foundation.gestures.BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
                rowsClearOfFade(size, containerSize, edge).let { m -> outer.calculateScrollDistance(offset - m, size + 2 * m, containerSize) }
        }
    }
    // (The popup's own scroll reads it where the scroll stands; lists and strips inside the popup keep their own way.)
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.foundation.gestures.LocalBringIntoViewSpec provides spec) {
        body { c -> androidx.compose.runtime.CompositionLocalProvider(androidx.compose.foundation.gestures.LocalBringIntoViewSpec provides outer, content = c) }
    }
}

/** The scroll of the popup around ([initialFocus] opens it at its top); null outside one, or where its body doesn't scroll. */
internal val LocalPopupScroll = androidx.compose.runtime.staticCompositionLocalOf<PopupScroll?> { null }

/** 852 (D755): at the top of a popup that is only text: when it is longer than the popup, the D-pad reads on through it. */
@Composable
internal fun ReadStop() { LocalPopupScroll.current?.state?.let { if (it.maxValue in 1 until Int.MAX_VALUE) ScrollStop(it) } }
internal class PopupScroll(val state: androidx.compose.foundation.ScrollState, val window: android.view.View)

/**
 * Pass 5 (D59): the control a popup opens on. Without it nothing had the focus when Start's game options or L1's
 * shortcuts opened, and the first D-pad press only put the focus in (QA walks: "focus=-" after opening). Asked a moment
 * after the popup is drawn, once its window takes the keys (as the popups that bring the focus back already do).
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun Modifier.initialFocus(): Modifier {
    val r = remember { FocusRequester() }
    // (838: Android may light another control first - a slider further down - and the popup scrolled to that one and stayed
    // there, its first lines out of sight. Once this one has the focus the popup is at its top, or as far down as this one needs.)
    val scroll = LocalPopupScroll.current
    val window = androidx.compose.ui.platform.LocalView.current
    val bring = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    var landed by remember { mutableStateOf(false) }
    LaunchedEffect(landed) { if (landed && scroll != null && scroll.window === window) { scroll.state.scrollTo(0); runCatching { bring.bringIntoView() } } }
    val got = remember { booleanArrayOf(false) }
    // (Update 361, Thor: its popups can open in touch mode, where a focus request does nothing — the window leaves it
    // first, as a D-pad press would. The menus are opened with buttons, so the focus ring belongs there anyway.)
    val view = androidx.compose.ui.platform.LocalView.current
    fun ask() {
        if (view.isInTouchMode) runCatching { view.requestFocusFromTouch() }
        runCatching { r.requestFocus() }
    }
    LaunchedEffect(Unit) {
        // (The popup's window takes the keys a little after it is drawn; asked before that, nothing happens.)
        // (Update 361, Thor: its window took the keys after the last try — the menus opened with nothing on, as before
        // D59. Tried for longer now, and again the moment the window takes the keys.)
        for (d in longArrayOf(80, 120, 200, 300, 400, 600, 900)) {
            kotlinx.coroutines.delay(d)
            if (got[0]) break
            ask()
        }
    }
    val win = androidx.compose.ui.platform.LocalWindowInfo.current
    LaunchedEffect(win.isWindowFocused) {
        if (!win.isWindowFocused || got[0]) return@LaunchedEffect
        kotlinx.coroutines.delay(30)
        if (!got[0]) ask()
    }
    return this.bringIntoViewRequester(bring).focusRequester(r).onFocusChanged { if (it.isFocused) { got[0] = true; landed = true } }
}

/** Update 501: the most of the screen's height a menu sheet (ShelfMenuDialog) takes; its list scrolls inside. */
internal const val MENU_SHEET_MAX_H = 0.94f
