# Voltcap 0.7.1 - release notes DRAFT (not published; for the owner's approval)

Status: **draft** - updated after the 804 verification (QA build 5b5f4e2: CI green, full suite 0 failures, `recheck` PASS on the
KONKR, popup gate + badges PASS on the RP Classic). Written in the cloud on 1 Dec 2026 from `SUMMARY.md` 762a-801 and the proposed scope in
`docs/claude/RELEASE_COMPLETION_CHECKLIST.md`. Nothing is tagged, bumped, merged or released. The final text depends on the
short hardware re-run of QA build 5dd805b (801) and the owner's checks. Edit freely.

## Scope (as proposed, owner decision)
- **In:** PR #24 (layout polish and fixes after 0.7.0) and PR #26 (Status Bar 2.0 as a **preview, off by default**).
- **Not in:** AutoTDP / Heat guard changes (PR #25, waits for HW-40), Smart Artwork fallback, pixel font, Game Boy family geometry,
  new integrations (Switch runtimes, PXPlay).

## Release notes (user-facing)

### New
- **Status Bar 2.0 (preview, off by default).** Settings > Appearance > Status bar 2.0 preview. A cleaner status bar designed for
  every home layout: it moves out of the way of each layout's own header, shows the whole bar for a few seconds when a controller
  connects, and can be shown in full with a button combination. You can turn it on for one layout only. With the preview off, the
  status bar is exactly as before.
- **Name and logo alignment.** Settings > Home > Name & logo > Alignment: left, centre, right or as the layout is designed, for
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
- **Readability and accessibility:** stronger contrast for white text over cover art and on the status bar, larger touch areas
  for thin controls, and screen-reader names for icon-only buttons.
- **Popups and game windows** stay whole on small screens at large font sizes (every layout checked on a Retroid Pocket Classic).

### Fixed
- Game windows on small screens at large font sizes (Side menu, Cube, Cardboard box, Panel dashboard, Cinema) show their page
  text whole - checked on every layout on a Retroid Pocket Classic (popup gate 53 / 53 at x1.0 and x1.3).

*(Not listed on purpose: problems introduced and fixed within this round's own QA builds - e.g. D441, the Pocket camera meter crash,
and D409, the crowded Status Bar 2.0 preview - never reached a release.)*

## Before publishing (owner steps - not done)
1. ~~Short hardware re-run~~ DONE on 804 / 5b5f4e2 (packet `docs/claude/hw_handoffs/20261201-5b5f4e2.md`; D434 PASS); left: the owner checks (`OWNER_CHECKS.md`).
2. Merge order PR #26 -> PR #24 -> main (owner approval).
3. Version: `versionCode` 81 -> 82, `versionName` 0.7.0 -> 0.7.1 (`app/build.gradle.kts`) - a production-identity change, owner approval.
4. Release build signed on the owner's PC (keys never in the cloud), `freeze_rc.py`, `apk_secret_scan.py` with the real props,
   `tools/release/PRE_RELEASE_CHECKLIST.md` (its device sections), GitHub release (GITHUB_RELEASE.md).

## Cloud pre-release dry run (1 Dec 2026, on the frozen 801 code)
| Check | Result |
|---|---|
| Package `com.shelf.launcher`, version | PASS - package unchanged; version still 0.7.0 (81): **bump needed** (step 3) |
| Full unit suite on 5dd805b (801) / b586656 (803), Linux | PASS - 5 312 / 5 316 tests, 0 failures, 0 errors |
| Static checks (strict), QA self-tests, guard tests | PASS |
| CI on the build commit 5dd805b and the freeze commit e4a3351 | PASS (all green) |
| Pinned QA APK 224e324b... re-hashed; guard check-apk | PASS - QA package, pinned QA key |
| `apk_secret_scan.py` on the pinned QA APK | PASS for credential field names; **0 values compared** - the real ScreenScraper / IGDB values are not in the cloud: run it on the PC on the release APK |
| Bundled ROMs / BIOS / disc images in `app/src/main` | none found (only the generated music `.ogg` and original scene art) |
| API keys / tokens in log calls | none found by a source scan |
| `SwitchHome.kt` deleted | yes |
| "Switch" in names | internal code names only (`TileSwitch`, `SwitchLabel` for the Switch game-card sticker, toggle widgets); no user-facing label found in this pass - owner glance |
| Device sections (start-up, features, tuner, ideas, backup) | NOT TESTED - hardware / owner |
