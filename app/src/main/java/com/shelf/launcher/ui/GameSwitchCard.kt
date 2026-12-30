package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.shelf.launcher.device.ChargeLimiter
import com.shelf.launcher.device.DeviceControl
import com.shelf.launcher.device.DeviceControls
import com.shelf.launcher.device.GameSwitch
import com.shelf.launcher.device.GameSwitchStore
import com.shelf.launcher.device.GameSwitches
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What this handheld lets a game set: its button layout, the screen's rates, the charge limit. */
internal class GameSwitchHardware(val buttons: Boolean, val rates: List<Int>, val limit: Boolean) {
    val any get() = buttons || rates.size > 1 || limit
}

/**
 * Game settings: the handheld's buttons, screen rate and charge limit while this game runs - or while any game of its console does
 * ([platform], ROMs). Set when the game starts, put back when you return. Nothing where the handheld has none of them to set.
 */
@Composable
internal fun GameSwitchCard(gameKey: String, platform: String? = null, consoleName: String? = null, hardware: GameSwitchHardware? = null) {
    val context = LocalContext.current
    val found by produceState(hardware) {
        if (value == null) value = withContext(Dispatchers.IO) {
            runCatching {
                val can = DeviceControls.available(context)
                val rates = DeviceControls.refreshRates(context).map { Math.round(it) }.distinct()
                GameSwitchHardware(
                    DeviceControl.CONTROLLER_STYLE in can, if (com.shelf.launcher.device.RootShell.available) rates else emptyList(),
                    ChargeLimiter.currentStatus(context) != ChargeLimiter.Status.UNSUPPORTED
                )
            }.getOrNull()
        }
    }
    val hw = found?.takeIf { it.any } ?: return
    val store = remember { GameSwitchStore(context) }
    val console = platform?.takeIf { it.isNotBlank() }
    var forConsole by remember(gameKey) { mutableStateOf(false) }
    var version by remember { mutableStateOf(0) }
    val own = remember(gameKey, version) { store.get(gameKey) }
    val shared = remember(console, version) { console?.let { store.get("plat:$it") } }
    val name = consoleName ?: console.orEmpty()
    // (Without its own the game follows its console's, and that is what shows.)
    val now = (if (forConsole) shared else own ?: shared) ?: GameSwitch()
    fun save(s: GameSwitch?) {
        store.put(if (forConsole) "plat:$console" else gameKey, s)
        GameSwitches.changed(context)
        version++
    }
    ShelfCard {
        SectionLabel("Buttons and screen while playing")
        MutedNote(
            when {
                forConsole -> "For every $name game without its own choice here. Put back when you return to Voltcap."
                own == null && shared != null -> "As for all $name games. A choice here is this game's own."
                else -> "Set when the game starts, put back when you return to Voltcap."
            }
        )
        if (console != null) {
            Spacer(Modifier.height(8.dp))
            ChipFlow {
                Chip("This game", accent = !forConsole) { forConsole = false }
                Chip("All $name games", accent = forConsole) { forConsole = true }
            }
        }
        if (hw.buttons) {
            Spacer(Modifier.height(8.dp))
            ChoiceLabel("Buttons", bottom = 6.dp)
            ChipFlow {
                Chip("Unchanged", accent = now.buttons == null) { save(now.copy(buttons = null)) }
                Chip("Xbox", accent = now.buttons == "XBOX") { save(now.copy(buttons = "XBOX")) }
                Chip("Retro", accent = now.buttons == "NINTENDO") { save(now.copy(buttons = "NINTENDO")) }
            }
        }
        if (hw.rates.size > 1) {
            Spacer(Modifier.height(8.dp))
            ChoiceLabel("Screen refresh rate", bottom = 6.dp)
            ChipFlow {
                Chip("Unchanged", accent = now.refreshHz == null) { save(now.copy(refreshHz = null)) }
                hw.rates.forEach { hz -> Chip("$hz Hz", accent = now.refreshHz == hz) { save(now.copy(refreshHz = hz)) } }
            }
        }
        if (hw.limit) {
            Spacer(Modifier.height(8.dp))
            ChoiceLabel("80 % charge limit", bottom = 6.dp)
            ChipFlow {
                Chip("Unchanged", accent = now.chargeLimit == null) { save(now.copy(chargeLimit = null)) }
                Chip("On", accent = now.chargeLimit == true) { save(now.copy(chargeLimit = true)) }
                Chip("Off", accent = now.chargeLimit == false) { save(now.copy(chargeLimit = false)) }
            }
        }
        if (!forConsole && own != null && shared != null) {
            Spacer(Modifier.height(8.dp))
            ChipFlow { Chip("As for all $name games") { save(null) } }
        }
    }
}

/** Settings › Theme › Controller lights: the stick lights as a battery or temperature light. */
@Composable
internal fun StatusLightCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(com.shelf.launcher.device.StatusLight.mode(context)) }
    androidx.compose.foundation.layout.Box(modifier) { ShelfCard {
        SectionLabel("Stick lights as a status light")
        MutedNote("Battery: green to red as it empties. Temperature: blue to red as the chip warms up. Also while you play.")
        Spacer(Modifier.height(8.dp))
        ChipFlow {
            com.shelf.launcher.device.StatusLight.Mode.values().forEach { m ->
                Chip(m.label, accent = mode == m) { mode = m; com.shelf.launcher.device.StatusLight.set(context, m) }
            }
        }
    } }
}
