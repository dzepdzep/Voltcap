# Voltcap 0.7.2 - release notes and path (PREPARED, not merged, tagged or published - waits for the owner's approval)

Branch `claude/beautiful-edison-au83l0` (v0.7.1 + updates 818, 819, 820). Version 0.7.2 / 83.

## Release notes (user-facing)

### New
- **BIOS Manager** (Settings > Emulators). Finds the BIOS files you already have by their content, whatever they are called; shows what each
  console's emulator has and misses, wrong files and duplicates; and builds one tidy folder with only what you need. Export it as a zip and
  import it on your other handheld. Files you do not need can be
  deleted there, one by one or together; nothing goes without asking you, and Voltcap never downloads a BIOS.

### Fixed
- **ScreenScraper and IGDB work without developer keys again.** 0.7.1 was built without the address of Voltcap's own service, so it asked
  for a ScreenScraper developer ID and IGDB keys. Your account is still saved: after this update it signs in again by itself.
- **Apps show their own icon in every game window**, not the same "Android" plate, and games without art no longer leave an empty frame.
  Also on the Hero wheel, TV room, Pocket camera, Terminal and Hero tiles.
- **Steam achievements for games added through DroidDeck.** Voltcap finds the game on Steam by its id or exact title; the achievements
  window says why when it can't, and takes an AppID or store link.
- **Steam's name on the CD** reads again on the home and in the game window, as in Inspect.
- **Small 4:3 screens (Retroid Pocket Nova):** names, pictures and the status bar no longer collide in Library, Live tiles, Magazine and
  the Twin layouts; text in the game windows no longer runs over decoration or touches the line above it; Art library's Details button
  can be read; long names in Orbit's window take two lines.

### Changed
- **Achievements stands beside Play and Details in the game windows;** Inspect is behind More.

## Before it can be published
1. CI green on the branch head (both images) and the QA app checked on the owner's device (HW-44, HW-45, HW-46).
2. Owner's approval -> pull request to `main`, merge commit.
3. On the PC (keys stay there): **`voltcap_api.properties` must be in the build folder** - copy it from the folder v0.7.0 was built in. The
   release build stops without it now. Then RELEASE_0.7.1_PLAN.md section 5 with 0.7.2 / 83; `apk_secret_scan.py` must say
   "service address: built in" for both APKs.
4. Before publishing, on one handheld: Settings > Accounts > ScreenScraper asks for username and password only; IGDB offers "Turn on".
5. Owner's approval -> tag `v0.7.2`, GitHub release.
