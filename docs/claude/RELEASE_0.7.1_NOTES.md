# Voltcap 0.7.1 - release notes (FINAL TEXT, not published - waits for the owner's release approval)

Release candidate: QA build 806 (Status Bar 2.0 as the only status bar, owner 1 Dec) + version 0.7.1 / 82. Plan, open checks and build steps:
`docs/claude/RELEASE_0.7.1_PLAN.md`. Nothing is merged, tagged or published.

## Scope
- **In:** PR #24 (layout polish and fixes after 0.7.0) and PR #26 (**Status Bar 2.0 - replaces the original status bar**).
- **Not in:** AutoTDP / Heat guard changes (PR #25), Smart Artwork fallback, pixel font, Game Boy family geometry, new integrations.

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

### Fixed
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

Fixed
- Game windows on small screens at large font sizes show their text whole.
```
