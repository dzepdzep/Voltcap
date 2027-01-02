# The release after v0.7.2 - release notes and path (DRAFT, nothing merged, nothing published)

Branch `claude/volt-iq-museum`: v0.7.2 plus updates 835 to 956, with the second-screen line joined in (935). `main` is still v0.7.2 (7feda0fa) and merges in
without a conflict. Name: 0.8.0 is the suggestion (much more than a fix release); the owner decides. When it is decided: this file becomes
`RELEASE_<version>_NOTES.md` (tools/release/ci_release.py reads it from there), `versionName` / `versionCode` 84 in app/build.gradle.kts.

## Release notes (user-facing)

### New
- **Two screens, one launcher.** On the AYN Thor and other handhelds with a second screen, every layout has a lower screen of its own that goes on
  where the main one ends: more about the game you are on, more games like it, achievements, music, your week. It stays there beside games and ordinary apps, both
  screens dim and wake together, and the screensaver is on both. Settings > Screens has three ways to use it.
- **Choose a layout by its picture.** All 53 in six groups, one press to choose, one to apply.
- **Windows in the look of your layout.** Menus, lists and messages take the style of the home you picked (Settings > Theme, on by default).
- **Play calendar.** A month of what you played on which day, with covers, achievements and a flame for days in a row. Under Stats, as an L1 shortcut,
  as a home part and as a widget.
- **PlayStation games from PXPlay.** Put a PS5 or PS4 game you stream into Voltcap as its own game with cover and play time, and start it from here (Settings > Library > PXPlay games; needs PXPlay 9).
- **What should I play?** Ask for something to continue, achievements to hunt, short games, easy on the battery or ready without internet. Every pick says why. Battery use is
  measured on your handheld; where nothing is known, it says so.
- **Volt Museum (first version).** Walk through rooms with the games you have mastered on RetroAchievements or Steam, the ones you played most, the ones you finished, and your consoles. The day you mastered a game is engraved in gold in its frame.
- **Achievements page.** Filters as tabs, the list on the left, the achievement you are on in full on the right. Made for the controller. Steam lists load much faster.
- **Cartridges, cases and boxes like the real ones.** All drawn cartridges were measured on photographs; cases and boxes without a scan have sides laid out like the real ones.
- **173 layout presets,** many with news, achievements, a game clip or your music in a fitting place, each with backgrounds suggested for it. Switch those parts on and off with one press (R1 > Home parts).
- **Easy to see.** One switch for a thick frame, stronger writing and solid panels.
- **Peanuts Native saves** in the Google Drive sync.
- **Tile home, Big cover.** The game you are on as one tall cover, the others beside it.

### Improved
- **A shorter first start:** five steps, and you pick your home from pictures.
- **Settings are short and simple:** fewer sections, only the choices people use on each page, one sentence for each. Everything else is one press away ("More on this page") and in the search; your own values stay.
- **The same buttons in every window:** L1 / R1 the page, L2 / R2 a big step, X order, Y look, B back.
- **Game windows:** each layout's window has its own Details, Achievements and Options pages, without empty halves. Cube menu's is new: its own room, with the game on the cube.
- **Recaps** for the week, month and year, and the **Save Vault**, look new.
- **Smoother:** many layouts do far less work while you move, above all Case stacks, Voltcap row and the Hero carousel.
- **Swipe through the games** in every layout.
- **Search finds names with accents** typed without them (pokemon finds Pokémon), and such names stand with their letter in the list.
- **Long names stay clear** of the achievements, music player and other parts you put beside them, and keep their size; the parts stand still from game to game.
- **Whole covers,** never cut and without blurred copies behind them; names stay readable on light pictures and in light themes.

### Fixed
- **The charge limit no longer wakes the handheld** again and again at 80 % where it cuts the charger off.
- Voltcap's second screen no longer closes when you open an ordinary app.
- Saves, stars and covers set while a sync runs are kept, and an empty save never replaces a good one without asking.
- A logo, clip or picture that could not be loaded without internet is looked up again later.
- Apps such as the gallery no longer show up in the screensaver.
- Many smaller faults in all layouts.

### Changed
- **The power tools are gone** (power tiers, AutoTDP, underclocking, fan curves, Heat guard, sleep helper). The first start gives your handheld its own values back. The charge limit, the
  battery information and the overlay stay.
- **The text sizes "Large" and "Larger" are gone.** Voltcap follows Android's own text size.

## Before it can be published
1. CI green on the branch head (both images).
2. Handhelds (QA app, CURRENT_TASK.md): the Flip 2 (HW-130 1, 3, 4; HW-131.7; HW-124, the wake at 80 %) and the Thor (HW-130, HW-131); crashes, lost settings or a broken second screen stop the release, small looks don't.
3. Update over v0.7.2 keeps everything: settings, covers, saves, home layout. First start of this version with an old power limit still held (checklist section 5).
4. The owner's clear yes -> version set, pull request to `main`, merge commit -> release build on GitHub (the owner's tap on `voltcap-release`) -> draft checked (signer, version, service address) -> the owner's clear yes -> published.
