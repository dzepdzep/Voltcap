package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ScreenScraperDialog(
    connected: Boolean,
    username: String?,
    statusMessage: String?,
    onConnect: (devId: String, devPassword: String, username: String, password: String) -> Unit,
    onDisconnect: () -> Unit,
    onDismiss: () -> Unit
) {
    com.shelf.launcher.Breadcrumbs.mark("ScreenScraperDialog")
    var devId by remember { mutableStateOf("") }
    var devPassword by remember { mutableStateOf("") }
    var user by remember { mutableStateOf(username ?: "") }
    var password by remember { mutableStateOf("") }
    // Update 516: with Voltcap's own developer key built in, only the person's account is asked for.
    val builtInKey = remember { com.shelf.launcher.data.ScreenScraperDevKey.builtIn != null }
    // Batch 520: the check can take up to a minute when ScreenScraper is busy — one press, and say so.
    val testing = statusMessage == SS_TESTING_MESSAGE

    ShelfDialog(
        icon = Icons.Filled.Image,
        title = "ScreenScraper",
        subtitle = "Box art, screenshots, fan art and logos for ROMs.",
        onDismiss = onDismiss,
        maxContentHeightFraction = 0.7f,
        footer = {
            Chip("Back", accent = false, onClick = onDismiss)
            if (connected) {
                Chip("Disconnect", accent = false, onClick = onDisconnect)
            } else {
                Chip(
                    if (testing) "Checking…" else "Connect",
                    enabled = !testing && if (builtInKey) user.isNotBlank() && password.isNotBlank() else devId.isNotBlank() && devPassword.isNotBlank(),
                    onClick = { onConnect(devId, devPassword, user, password) }
                )
            }
        }
    ) {
        if (connected) {
            ConnectedCard(
                title = if (username != null) "Connected as $username" else "Connected",
                detail = "Choose ScreenScraper under Settings › Library › Covers & details › Artwork source to try it first, " +
                    "or leave it as a fallback. Then run \"Re-scrape everything\" to refresh existing art. " +
                    "It only covers ROMs — apps keep SteamGridDB or their own icon."
            )
        } else {
            if (!builtInKey) ShelfCard {
                SectionLabel("Developer key (once per app)")
                MutedNote(
                    "This copy of Voltcap was built without Voltcap's own ScreenScraper access, so it asks for a developer ID. " +
                        "A normal Voltcap release only needs your account: update Voltcap from its GitHub page. For a copy you " +
                        "built yourself, request a developer ID on screenscraper.fr › Forum › \"Demande d'accès API\"."
                )
                Spacer(Modifier.height(10.dp))
                ShelfTextField(devId, { devId = it }, "Developer ID")
                Spacer(Modifier.height(8.dp))
                ShelfTextField(devPassword, { devPassword = it }, "Developer password", password = true)
            }
            if (!builtInKey) Spacer(Modifier.height(12.dp))
            ShelfCard {
                SectionLabel(if (builtInKey) "Your ScreenScraper account" else "Your ScreenScraper account (optional)")
                MutedNote(
                    if (builtInKey) "Your normal, free screenscraper.fr login (create one there if you don't have it yet)."
                    else "Your normal, free screenscraper.fr login. Without it scraping still works, but with a " +
                        "much smaller daily limit and slower responses when the site is busy."
                )
                Spacer(Modifier.height(10.dp))
                ShelfTextField(user, { user = it }, "Username")
                Spacer(Modifier.height(8.dp))
                ShelfTextField(password, { password = it }, "Password", password = true)
            }
        }
        statusMessage?.let {
            Spacer(Modifier.height(12.dp))
            MutedNote(if (testing) "$it ScreenScraper can take up to a minute to answer when it's busy." else it)
        }
    }
}

/** The status shown while the account is being checked (LauncherViewModel.connectScreenScraper). */
internal const val SS_TESTING_MESSAGE = "Testing ScreenScraper…"

/** Batch 520: how long a status message stays: 3.5 s, plus time to read a long one (55 ms per character past 60), at most 10 s. */
internal fun statusReadMs(message: String): Long = (3500L + 55L * (message.length - 60).coerceAtLeast(0)).coerceAtMost(10_000L)
