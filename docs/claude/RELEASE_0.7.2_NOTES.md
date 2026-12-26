# Voltcap 0.7.2 - release notes and path (**PUBLISHED 26 Dec 2026, 02:43 UTC**, tag v0.7.2 = `main` 7feda0fa)

Branch `claude/beautiful-edison-au83l0` (v0.7.1 + updates 818 - 834). Version 0.7.2 / 83.
**25 Dec 2026, owner: "Everything in v0.7.2"** - the first draft (release 497037232, `main` 05e877a2, updates to 824) has a crash in every text field (D597) and is replaced, never published:
updates 825 - 834 go in too. HW-57 on the Flip 2 PASSED on 25 Dec 2026 (0 crashes). Order: pull request to `main`, merged with a merge commit -> signed build (the owner's tap) -> new draft -> the owner's clear yes to publish.
**26 Dec 2026: the new draft is release 497930633** (`main` 7feda0fa, run 51859266381; Voltcap-0.7.2.apk SHA-256 90a5e3908e2c2955df2be09f2eca58c201ffea53279a826695c851fa21737160). Files, signer 88ce4b67, 0.7.2 / 83 and the service address checked. Published by the owner without step 4 below: the signed app itself was not started on a handheld before (NOT TESTED).

## Release notes (user-facing)

### New
- **BIOS Manager** (Settings > Emulators). Finds the BIOS files you already have by their content, whatever they are called; shows what each
  console's emulator has and misses, wrong files and duplicates; and builds one tidy folder with only what you need. Export it as a zip and
  import it on your other handheld. Files you do not need can be
  deleted there, one by one or together; nothing goes without asking you, and Voltcap never downloads a BIOS.

- **Steam achievements like all others.** Steam games use the same achievements page - four views, filters, sorting, progress - in every layout's window; sign in under
  Settings > Achievements.
- **New unlock animations.** A new achievement appears over the game window you are looking at. Three looks: Volt capsule, Trophy flip and Glow burst (Settings > Achievements).
- **Games without a cover show their console** instead of an empty frame, on every layout, in lists and in the background. 13 more consoles and stores have a logo.

### Improved
- **Smoother movement on every layout:** no small hop when a row comes to rest, no blinking cards, no spines moving to and fro.
- **Nothing jumps from game to game.** Names, facts and the Play button stay where they are while you move, and in a game window while its details come in.
- **Settings tidied up:** achievements, home app, cover light, charging and others are where you look for them; the pages share one even look.
- **Sharper covers and logos:** pictures are read at the size they are shown, and small logos are no longer jagged.
- **R1 panel:** captions are whole, tiles no longer touch on 4:3 screens, every tile does something, and holding one opens its setting.
- **Clocks** all change with the minute.

### Fixed
- **ScreenScraper and IGDB work without developer keys again.** 0.7.1 was built without the address of Voltcap's own service, so it asked
  for a ScreenScraper developer ID and IGDB keys. Your account is still saved: after this update it signs in again by itself.
- **Apps show their own icon in every game window**, not the same "Android" plate, and games without art no longer leave an empty frame.
  Also on the Hero wheel, TV room, Pocket camera, Terminal and Hero tiles.
- **Steam achievements for games added through DroidDeck.** Voltcap finds the game on Steam by its id or exact title; the achievements
  window says why when it can't, and takes an AppID or store link.
- **Steam's name on the CD** reads again on the home and in the game window, as in Inspect.
- **The Voltcap row fills a 4:3 screen** to its edge, also with the first game wide.
- **Game looks on every layout:** the console badge sits on the cartridge, disc or case instead of floating above it; cases and discs stand on the
  floor in Case stacks and the Cube menu; the frame fits a spine; Dashboard and Side menu show a wide card whole; the Hero wheel has the
  Wide, Hero and Screenshot looks.
- **Small 4:3 screens (Retroid Pocket Nova):** names, pictures and the status bar no longer collide in Library, Live tiles, Magazine and
  the Twin layouts; text in the game windows no longer runs over decoration or touches the line above it; Art library's Details button
  can be read; long names in Orbit's window take two lines.
- **Large text on small screens:** the game windows of File select, Bubbles, Pocket ribbon and Terminal show everything whole, also for
  consoles with a long name; pictures no longer spill out of the Dashboard and Side menu windows.
- **A category with only a few games moves smoothly.** With Endless on, games no longer jump from one side to the other or slide back and forth; the
  Voltcap row and Cross menu show all three games of a category of three.
- **Typing:** the cursor stands behind a name you change, and after typing the D-pad goes on where you were, also when you opened the field by touch.
- **Timeline's heading** is no longer cut off at the bottom.

### Changed
- **Achievements stands beside Play and Details in the game windows;** Inspect is behind More.

## Before it can be published
1. CI green on the branch head (both images) and the QA app checked on the owner's device (HW-44, HW-45, HW-46, HW-47).
2. Owner's approval -> pull request to `main`, merge commit.
3. Either on GitHub (tools/release/GITHUB_RELEASE.md section 5, after the one-time set-up on the PC), or on the PC: **`voltcap_api.properties` must be in the build folder** - copy it from the folder v0.7.0 was built in. The
   release build stops without it now. Then RELEASE_0.7.1_PLAN.md section 5 with 0.7.2 / 83; `apk_secret_scan.py` must say
   "service address: built in" for both APKs.
4. Before publishing, on one handheld: Settings > Accounts > ScreenScraper asks for username and password only; IGDB offers "Turn on".
5. Owner's approval -> tag `v0.7.2`, GitHub release.
