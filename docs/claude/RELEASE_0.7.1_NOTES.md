# Voltcap 0.7.1 - release notes (FINAL TEXT, not published - waits for the owner's release approval)

Release candidate (consolidated, owner-approved scope 3 Dec): `claude/release-0.7.1-autotdp` - see `RELEASE_0.7.1_RC_CHECKLIST.md` for the pinned QA build. Version 0.7.1 / 82.
Final gate: `docs/claude/RELEASE_0.7.1_RC_CHECKLIST.md`; build steps: `docs/claude/RELEASE_0.7.1_PLAN.md` sections 4-6. Nothing is merged, tagged or published.

## Scope
- **In:** PR #24 + PR #26 (Status Bar 2.0 and the stabilization rounds), Smart Artwork (Automatic default), native runtimes (Peanuts /
  Banana Native, NUP / Nutshell entries, Joey64), theme-colour controller lights, AutoTDP / performance controls (PR #25, hardware-validated
  HW-38 / HW-39 core / HW-40 on the RP Classic) with the **fan unchanged from 0.7.0** (779 fan changes off until HW-36), D511 / D512 tuner fixes.
- **Not in:** PXPlay, pixel font, Game Boy family geometry; deferred defects D444, D492, D493, D510, D513, D514.

## Release notes (user-facing)

### New
- **A new status bar, designed for each layout.** The clock, battery and alerts now sit the layout's own way instead of in a band
  across the top: in the layout's own header line, as a small cluster in a corner over the art, or - on full-screen "machines" such as
  Arcade, Case flow, Night and Bar - just the essentials, with everything shown for a few seconds when something changes (a controller
  connects, a notification comes in) or on a button combination ("Show the whole status bar"). The space the old band took goes back to
  the layout. Channel and the Pocket layouts show battery and alerts in their own header. Your settings carry over: shown / hidden,
  Follow layout / Always / Minimal, the layout's style or plain. New in Settings › Home › Extras › "Status bar on <layout>": pick another
  placement for the layout you're on, how long the whole bar shows, and a live preview.
- **Name and logo alignment.** Settings › Home › Name & logo › Alignment: left, centre, right or as the layout is designed, for
  every layout or only the one you're on.

- **Missing artwork filled in automatically.** Games without wide art show their cover whole on wide cards, apps get a sharp icon
  capsule, and anything else a clean console-coloured plate - never a blank tile. Settings › Home › "Missing wide artwork" (Automatic,
  As designed, Crop to fill); if you already picked one, it stays.
- **Native Switch runtimes.** Peanuts Native and Banana Native entries (`.nutshell`) are found by the scan, listed once per game,
  and launch in their runtime; a game's update (`.nup`) beside its dump is handed over with it. Game settings › Emulator says what the
  runtime will do with the game.
- **Joey64 for Nintendo 64 and 64DD.** Detected when installed, offered per console and per game; `.ndd` / `.d64` disks are recognised.
- **Performance controls for the game you're playing.** The R1 panel's Power / AutoTDP / Underclock act on the active game (saved to
  its own profile, or for this session only), with Undo; the tuner recovers stock clocks after a crash or force-stop.

### Improved
- **Text is never cut off.** Game names, buttons, labels and menu titles across the home layouts and game windows now show in
  full at large font and display sizes: they wrap at word boundaries, shrink to a size that stays readable, or slide gently when
  there is no other way - never "…" and never a word broken in two. This covers, among others, Arcade, Bar, Cardboard box,
  Resume, Bubbles, Art library, Card binder, Hero, Terminal, Green core, Twin icons, the Pocket pages, TV room and Magazine.
- **Fill the row.** On Dashboard and Side menu with "Fill the row" on, the selection keeps going through every game instead of
  jumping back to the first card.
- **Disc station.** A game that came on a cartridge is labelled "Disc View"; real CD and DVD games keep their CD-ROM / DVD-ROM labels.
- **Small tiles without cover art** (Twin icons, Twin desk and similar) give the game's name the whole tile: the console badge and
  the corner chips (achievement progress, Metacritic) step aside, so short names fit whole on two lines; the game window still
  shows the progress.
- **Night and Bar** handle very long and unusual game names, and Night shows each game's console.
- **Pocket camera and Pocket classic** pages: the album, medals and order keys are tidier and always readable.
- **Quieter on low-power handhelds.** On handhelds with little memory and on the Retroid Pocket Classic, the background gameplay
  clip now holds its frame after 30 seconds without a press and plays on with the next one (Device › Battery saver › "Pause
  gameplay clips when idle"). Only when you haven't chosen yourself - your own setting is kept; other devices are unchanged.
- **Readability and accessibility:** stronger contrast for white text over cover art and on the status bar, larger touch areas
  for thin controls, and screen-reader names for icon-only buttons.
- **Popups and game windows** stay whole on small screens at large font sizes (every layout checked on a Retroid Pocket Classic).
- **Category strips scroll.** Settings, Library, Pocket Quest, Live tiles and the other strips show every category as a whole tab and
  scroll smoothly - no more "+3" counters. The category you're in is always fully visible, also right after a wrap from the last to
  the first, and the games shown always match it.
- **One clean left edge.** On Classic, Hub, Bar and Hero tiles the title, its details, the Play button, the category strip and the
  game row now line up on the same left edge.
- **The battery percentage stays.** When the status bar gets crowded, RetroAchievements points give way before the battery percentage.
- **Names on games without cover art** are shown whole on small tiles (long names wrap and condense instead of fading), and once -
  never a second caption over the name, also when a cover link fails to load.
- **Settings with a controller:** searching a setting puts the focus right on it; ▶ stays inside a row of choices; ▼ moves to the
  next setting instead of jumping to the top of the page.

### Fixed
- Restore stock could leave the CPU at its lowest speed until a reboot on some Snapdragon handhelds (RP Classic).
- After the app was closed by force with a power limit active, the limit could stay on.
- Theme-colour controller lights are softer (less saturated, same hue), with brightness and saturation sliders.
- The category name was shown twice on Resume, and Cover details' category label could sit over the game's title.
- The Alignment preview in Settings now shows exactly what the Classic home draws.
- Game windows on small screens at large font sizes (Side menu, Cube, Cardboard box, Panel dashboard, Cinema) show their page
  text whole - checked on every layout on a Retroid Pocket Classic (popup gate 53 / 53 at x1.0 and x1.3).

*(Not listed on purpose: problems introduced and fixed within this round's own QA builds - e.g. D441, the Pocket camera meter crash,
and D409, the crowded Status Bar 2.0 preview - never reached a release.)*

## GitHub release text (paste as the release notes)
```
Voltcap 0.7.1 - polish and readability

New
- A new status bar designed for each layout: in the layout's own header, as a small corner cluster over the art, or just the essentials
  on full-screen layouts (everything shows for a moment when something changes, or on a button combination). The old band across the top
  is gone and its space goes back to the layout. Your status bar settings carry over; Settings > Home > Extras > "Status bar on <layout>"
  adds a per-layout placement and the reveal time.
- Name and logo alignment: Settings > Home > Name & logo > Alignment - for every layout or only the one you're on.

Improved
- Text is never cut off: names, buttons, labels and menu titles show in full at large font and display sizes - wrapped at word
  boundaries, shrunk to a readable size or gently sliding; never "..." and never a word broken in two.
- Fill the row: Dashboard and Side menu go round through every game.
- Disc station: cartridge games show "Disc View"; CD and DVD games keep CD-ROM / DVD-ROM.
- Small tiles without cover art give the name the whole tile.
- Night and Bar handle very long names; Night shows each game's console.
- Pocket camera and Pocket classic pages: tidier, always readable keys.
- Low-power handhelds (and the Retroid Pocket Classic): the background gameplay clip pauses after 30 s idle unless you chose otherwise.
- Stronger contrast, larger touch areas for thin controls, screen-reader names for icon-only buttons.
- Category strips scroll smoothly with every category whole - no "+3" counters; the category you're in is always fully visible.
- Classic, Hub, Bar and Hero tiles line their title, details, Play button, category strip and games up on one left edge.
- A crowded status bar keeps the battery percentage before RetroAchievements points.
- Games without cover art show their name whole and only once, also when a cover fails to load.
- Settings with a controller: search lands on the setting, a row of choices keeps the focus, down goes to the next setting.

- Missing artwork is filled in automatically (cover whole on wide cards, sharp app icons, console-coloured plates); your own choice stays.
- Native Switch runtimes: Peanuts Native / Banana Native entries (.nutshell) found once per game and launched in their runtime.
- Joey64 (Nintendo 64 + 64DD) detected and offered per console and per game.
- Performance controls (R1 Power / AutoTDP / Underclock) act on the game you're playing, with Undo; stock clocks come back after a
  crash. Fan behaviour is unchanged.
- Theme-colour controller lights are softer, with brightness and saturation sliders.

Fixed
- Restore stock could hold the CPU at its lowest speed until a reboot (Snapdragon handhelds such as the RP Classic).
- A power limit could stay on after the app was force-closed.
- Game windows on small screens at large font sizes show their text whole.
- Resume showed the category name twice; Cover details' category label could cover the game's title.
- The Alignment preview now matches the Classic home.
```
