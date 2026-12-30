package com.shelf.launcher.ui

/**
 * 854: what is inside each sub-page of Settings, in one line under its name - a section's list only gave names ("Extras on the home screen"),
 * and to find a setting you opened one after the other. Every sub-page has one (SettingsHints854Test).
 */
internal object SettingsHints {
    private val lines = mapOf(
        "Move & resize (Edit Home)" to "Drag anything on the home screen where you want it",
        "Layout & presets" to "The 53 home layouts and their ready-made looks",
        "Layout options" to "Card size, spacing, colours and parts of the layout you use",
        "Round shortcuts" to "The round buttons: which ones, how big, where",
        "Name & logo" to "How the game's name and the category are written",
        "Next to the row" to "Title, stat boxes, Play button, game info and news",
        "Extras on the home screen" to "Status bar, clock, battery and play time",
        "Music player" to "Corner player, album art, lyrics and visualizers",
        "Details window" to "What opens when you press A on a game",
        "Animations" to "Moving between games, starting a game, the start-up intro",
        "Covers, cases & discs" to "Covers, wide pictures, cases, cartridges or discs; console badges",
        "Extra art packs" to "Cartridges, spines and 3D models to download",
        "Cards" to "Corners, glow, dimmed games, score and favourite star",
        "Frames & mastered games" to "The coloured frame, the shimmer and the mastered badge",
        "Artwork" to "Animated covers, which picture comes first, sharpness",
        "Themes & colours" to "All themes, your own colours, favourites that take turns",
        "Interface style" to "Glass, neon, CRT and other panels; the font",
        "Background" to "Game art, blur, your wallpaper, moving scenes",
        "Size & text" to "Easy to see, bigger or smaller cards, spacing and letters",
        "Effects & battery" to "Lite effects, picture quality and saving power",
        "Controller lights" to "The stick lights: theme colour, music, unlocks",
        "Achievements on cards & pop-ups" to "Progress on covers, rarity, unlocks while you play",
        "Achievement views" to "How a game's list and the big achievements screen look",
        "RetroAchievements & Steam" to "Which achievements are shown and where they come from",
        "Achievement look & unlocks" to "The badges' look and the animation of a new unlock",
        "Matching achievements" to "Find the achievements of games that show none",
        "Background music" to "Theme music or your own, volume, when it pauses",
        "Sound & feel" to "Menu sounds, vibration and your own sound files",
        "Video previews" to "Short clips while you rest on a game",
        "Hotkeys" to "Two buttons together for music, search, a random game",
        "Music buttons" to "Play, pause and skip from the controller",
        "Button legend" to "The strip of buttons at the foot; Xbox, retro or PlayStation letters",
        "What the buttons do" to "Every button of the home screen in one list",
        "Phone remote" to "Control Voltcap from your phone",
        "Scraping" to "Get missing pictures, clips and manuals",
        "Artwork source per look" to "A source of its own for covers, wide pictures, logos",
        "Artwork source" to "Where pictures are looked for first",
        "Details source" to "Where descriptions, years and scores come from",
        "Game details" to "Which details to download, and refreshing them",
        "Saved on this device" to "Saved pictures and data, and the space they may use"
    )

    fun of(subpage: String): String? = lines[subpage]
}
