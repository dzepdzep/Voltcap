package com.shelf.launcher.data

/**
 * Which SharedPreferences files travel between devices, and which don't.
 *
 * - GLOBAL: portable look and behaviour (theme, categories, favourites…).
 *   Backed up, exported, restored anywhere.
 * - DEVICE: only makes sense on the handheld it was made on (folders,
 *   emulator paths, screen layouts). Exported only when asked, and skipped
 *   on import when the backup came from another device.
 * - AUTH: sign-ins, tokens, sync connection state. Never exported, never
 *   backed up, never restored.
 * - INTERNAL: bookkeeping (crash guard, migrations, session). Never exported.
 *
 * To classify a new prefs file: add its name to one of the sets below. A
 * file that isn't listed is GLOBAL unless its name looks like a credential
 * or internal file (see [AUTH_PATTERN] / [INTERNAL_PATTERN]) — so a new
 * credential store called "…_credentials"/"…_encrypted" is safe by default.
 */
enum class SettingsScope { GLOBAL, DEVICE, AUTH, INTERNAL }

object SettingsScopes {
    /** Portable settings, listed for documentation and tests; unknown names default here anyway. */
    val GLOBAL_FILES = setOf(
        "appearance", "theme", "categories", "category_images", "collections", "favorites", "playtime",
        "recently_played", "ui_prefs", "screensaver", "scrape_options", "hidden_apps", "library_apps",
        "shortcuts", "physical_media", "metadata_cache", "art_cache", "art_overrides", "game_overrides",
        "layout_presets", "game_profiles", "ra_matches", "ra_icons", "screenshots", "screenshots_v2", "video_urls", "steam_games",
        // Update 202: the games' manual addresses (ManualLinks; the PDFs themselves are in the saved art).
        "manual_urls",
        // Platform artwork / maker / year, and your own platform order.
        "platform_media", "platform_order",
        // Update 911: the Steam games seen at 100 %, for Volt Museum (MuseumLedger; per Steam account).
        "museum_steam",
        // Update 321: each game's own spine fit (SpineFits).
        "spine_fit",
        // Update 450: ordinary apps' time in front for Continue playing (ContinueApps; per profile).
        "continue_apps"
    )

    /** Tied to this handheld's folders, emulators, screens or storage. */
    val DEVICE_FILES = setOf(
        "screen_layouts", "emulator_configs", "library_settings", "gamenative_settings",
        "art_storage", "hero_upscale", "first_run", "device_profile", "steam_import", "perf_settings",
        // Update 450: where Continue playing last read this handheld's usage record (ContinueApps).
        "continue_apps_scan",
        // Gesture hints already shown on this screen; what a game sets here (buttons, screen rate), charge limit and hidden accessories
        // of this handheld; where this device keeps its files; this device's web remote (and its PIN).
        "gesture_hint", "game_switches", "charge_limit", "accessories", "app_storage", "web_remote", "bios_check",
        // The face-button layout learned from this handheld's own controller.
        "system_button_layout",
        // Volume per app (the apps installed here), per game, and the mixer's method / pinned apps.
        "mixer", "mixer_games", "mixer_meta",
        // Shortcuts other apps added here (their IDs only exist on this device).
        "pinned_shortcuts",
        // (818) The Steam AppIDs of those shortcuts and of this device's .droiddeck files (SteamAppIds).
        "steam_app_ids",
        // Picked intro-video files (their addresses only exist on this device).
        "platform_intro",
        // Your own platform / game music (copied into this device's storage).
        "music_overrides",
        // (update 91) The R1 panel's tile order / hidden tiles / use counts: kept per device (its device tiles differ).
        "r1_tiles",
        // The battery watcher's measurements: only true of this handheld.
        "battery_watch",
        // 910: what each game used of THIS handheld's battery, and its frames here (PlayMeasure).
        "play_measure",
        // Which RetroAchievements account is the one playing on this device.
        "ra_account_slot",
        // (905: the power control and sleep mode are gone; their old files stay as they are, and the stick lights' choice is in "tuner".)
        "tuner", "sleep_radios",
        // Update 319: when each game's still cover was last looked for (this device's own look-ups).
        "still_cover_backfill"
    )

    /** Credentials and sign-in state (plus the plain-text names older versions fell back to). */
    val AUTH_FILES = setOf(
        "ra_credentials", "ra_credentials_encrypted", "ra_credentials_b", "ra_credentials_b_encrypted", "sgdb_settings", "sgdb_settings_encrypted",
        "igdb_credentials", "igdb_credentials_encrypted", "tgdb_credentials", "tgdb_credentials_encrypted",
        "screenscraper_credentials", "screenscraper_credentials_encrypted",
        "metadata_source", "metadata_source_encrypted", "rawg", "rawg_encrypted",
        "discord", "discord_encrypted", "spotify_encrypted", "Spotify", "cloud_sync", "cloud_sync_folders", "secure_store_flags",
        // Steam Web API key + SteamID.
        "steam_account",
        // RomM server + Client API token (update 93).
        "romm_credentials", "romm_credentials_encrypted"
    )

    /** Bookkeeping that must never be copied. */
    val INTERNAL_FILES = setOf(
        "session", "crash_guard", "migrations", "sync_status", "launch_context",
        // What this device has already shown as NEW, and disc serials read from this device's ROMs.
        "achievement_seen", "disc_serials",
        // Where the theme rotation is up to; sync history; what's running / was last launched here.
        "theme_rotation_state", "sync_log", "running_games", "emulator_guard", "quick_resume",
        // What a game's profile changed (buttons, screen rate, charge limit), to put back afterwards.
        "game_extras",
        // The handheld's own RGB settings held off by "Off", to put back exactly.
        "system_lights",
        // Which Voltcap tiles Android's Quick Settings menu holds here.
        "qs_tiles",
        // Update 144: this device's own sync id and the other devices' play (copied, two handhelds shared one id), the
        // RomM downloads Android is running here, and which radios sleep mode switched off here.
        "other_devices", "romm_downloads", "sleep_radios_state",
        // Batch 517: this installation's random ID for Voltcap's service (VoltcapService) — never travels.
        "voltcap_service",
        // 682bd: the old tuner's record of THIS handheld's own clocks, and whether they were put back (PowerRestore, 905).
        "power_restore", "tuner_stock", "tuner_stock_sim"
    )

    private val AUTH_PATTERN = Regex("(_encrypted$|credential|secret|token|password|oauth|api_?key|_auth$)", RegexOption.IGNORE_CASE)
    private val INTERNAL_PATTERN = Regex(
        "^(WebView|androidx\\.|com\\.google\\.|_?_?androidx_security|leakcanary|MULTIDEX|__)", RegexOption.IGNORE_CASE
    )

    /**
     * Keys inside otherwise-portable files that belong to this device. The
     * appearance file mixes both: lights and second-screen hardware, plus
     * paths and picked folders.
     */
    private val DEVICE_KEYS: Map<String, (String) -> Boolean> = mapOf(
        "appearance" to { key ->
            key.startsWith("lights_") || key.startsWith("second_") || key == "wallpaper_uri" ||
                key == "screenshot_folders" || key == "music_custom_name" || key == "music_custom_stamp"
        },
        // The game open right now on this handheld: brought to another device it would read as "a game is
        // running" there for hours (save downloads held back, play time added to the wrong device).
        // Update 202: also this handheld's own play-time counter and its repair marks (PlaytimeStore, playtime format 2):
        // brought to another device they'd be shared under that device's id too and count the same hours twice.
        "playtime" to { key ->
            key == "open_game" || key == "open_since" ||
                key == PlaytimeStore.KEY_OWN || key == PlaytimeStore.KEY_OWN_SEEDED || key == PlaytimeStore.KEY_OWN_SINCE
        }
    )

    fun scopeOf(name: String): SettingsScope = when {
        name in INTERNAL_FILES || INTERNAL_PATTERN.containsMatchIn(name) -> SettingsScope.INTERNAL
        name in AUTH_FILES || AUTH_PATTERN.containsMatchIn(name) -> SettingsScope.AUTH
        name in DEVICE_FILES -> SettingsScope.DEVICE
        else -> SettingsScope.GLOBAL
    }

    /** Device-specific keys inside a file that is otherwise [SettingsScope.GLOBAL] (e.g. some appearance keys). */
    fun isDeviceKey(file: String, key: String): Boolean = DEVICE_KEYS[file]?.invoke(key) == true

    /** True when [file] has any per-key device split. */
    fun hasDeviceKeys(file: String): Boolean = file in DEVICE_KEYS

    /** The scope of one entry: a device key inside a global file counts as DEVICE. */
    fun scopeOf(file: String, key: String): SettingsScope {
        val scope = scopeOf(file)
        return if (scope == SettingsScope.GLOBAL && isDeviceKey(file, key)) SettingsScope.DEVICE else scope
    }

    /** Friendly service name for an AUTH file, or null when it isn't a sign-in (e.g. metadata_source). */
    fun serviceOf(file: String): String? = when (file.removeSuffix("_encrypted")) {
        "ra_credentials" -> "RetroAchievements"
        "ra_credentials_b" -> "RetroAchievements (second account)"
        "sgdb_settings" -> "SteamGridDB"
        "igdb_credentials" -> "IGDB"
        "tgdb_credentials" -> "TheGamesDB"
        "screenscraper_credentials" -> "ScreenScraper"
        "rawg" -> "RAWG"
        "discord" -> "Discord"
        "steam_account" -> "Steam"
        "romm_credentials" -> "RomM"
        "cloud_sync" -> "Google Drive"
        else -> null
    }
}
