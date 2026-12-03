# Native runtimes: Peanuts Native (Switch) / Banana Native (Switch 2) — feature branch `claude/native-runtimes`

Owner 25 Nov 23:41: alternative external runtimes for compatible games on the EXISTING Switch / Switch 2 platforms, per console
and per game; documented frontend intents and `.nup`; no duplicate platforms or records; separate from the v0.7.0 RC.

## Sources checked (25 Nov 2026)
| Runtime | Official source | Release package | Frontend component | Game argument |
|---|---|---|---|---|
| Banana Native | git.eden-emu.dev/moceure/BananaNative (`android/FRONTENDS.md`, `NUP.md`; ba6094d, 22 Nov) | `dev.bananative.android` | `dev.bananative.android/dev.bananative.android.Launch` (alias of FrontendLaunch, no intent filters) | extra `game` = path ("most reliable"); also VIEW file:// / SAF URI, extra `title_id` |
| Peanuts Native | github.com/igawa6/peanuts-native (release 0.1.8, `peanuts/docs/LAUNCHERS.md`; 0766fc9, 25 Nov) — same author as Eden Duo | `dev.nxnative.android.peanuts` | `<pkg>/dev.peanuts.launch.LaunchActivity` (build-stable alias; upstream `<pkg>.Launch` also exists) | same forms |
`.nup`: single-file game format (github.com/a55uka/nup): base + updates + add-ons in one file, read-only for the runtimes.
Note: both projects' test builds use `dev.nxnative.android` (ambiguous) — not catalogued.

## What the branch does
- `data/NativeRuntimes.kt` (new): ids above; `romFor` — a game listed by its .nsp/.xci goes to a native runtime as the `.nup`
  of the same name beside it (the record, artwork, settings stay); `.nup` / game folder unchanged; other emulators untouched.
- `EmulatorCatalog`: "Peanuts Native" under `Switch`, "Banana Native" under `Switch2` (FILE_PATH in extra `game`).
- `EmulatorRegistry.suggestionsFor`: a console kept under its folder's spelling ("Switch 2", "switch_2") still gets Switch2's
  emulators (suggestions only; no console is renamed).
- `RomScanner`: `.nup` counts as a game in a console folder (so Switch 2 folders list them); a `.nup` beside the same game's
  dump never replaces the dump's record (format rank 45).
- Per-game selection: the existing Game settings › Emulator (update 326) — no new UI.
- Tests: `NativeRuntimesTest` (6) — catalog once per platform, launch profile, picker, romFor, scan identities.

## Not done / not verified
- Hardware launch: NOT VERIFIED — neither runtime is installed on the KONKR or RP Classic (read-only `pm list`, 25 Nov), and
  no prepared test game exists. Needs an installed runtime + a prepared (packed) game the owner owns.
- No compatibility filter in the picker yet (an .nsp without a `.nup` beside it is sent as-is; the runtime shows its own message).

## 813 (3 Dec 2026): Peanuts' `.nutshell` frontend entries + title IDs
Source: `peanuts/docs/LAUNCHERS.md` "Frontend folder" and "The launch contract", `android/FRONTENDS.md` (github.com/igawa6/peanuts-native,
read 3 Dec 2026). An entry is `<game name> [<title ID>].nutshell`, two lines `Peanuts Native <application ID>` / the title ID; a frontend
lists `nutshell` beside `nup` and starts it with the extra `game` = its path (the app then starts the game by its title ID: a ready game at
once, else its Home with the game). The extra `title_id` (a game already in the app's library) is documented; not used here.
- **Scan:** `.nutshell` is a game in a console folder; a folder named `peanutsnative` (the doc's ES-DE example) is Switch; in a folder that
  names no console, the entry's first line decides (Banana Native's application ID: Switch 2, else Switch) - no new console.
- **No second record:** an entry whose title ID (an update's counting as its base game's) matches another file of the scan - in its folder
  or any other - is left out and reported as a duplicate; the dump / `.nup` keeps the record (rank 46, behind `.nup`'s 45). Two entries of
  one game: the first kept.
- **Launch:** an entry opens in the app that wrote it (its first line), whatever emulator the console uses: Banana Native by its component,
  any other build by Peanuts' fixed alias `<applicationId>/dev.peanuts.launch.LaunchActivity`; path in the extra `game`.
- **Compatibility (the checklist's filter, from the files only):** Game settings › Emulator shows what the runtime will do - nothing to
  say when it opens the game (a `.nup`, a game folder, a dump with its `.nup` beside it); "opens its own Home with this game first, to
  prepare it" for a plain dump (the documented behaviour); "always opens in <app>" for an entry. Nothing is hidden or guessed from the title.
- **Tests:** `NutshellEntries813Test` (5) + `NativeRuntimesTest` (6); data-package suite 248 / 248 before the note.
- **Not verified:** hardware launch (no runtime installed on the QA handhelds; needs a game the owner owns, prepared in the app). Peanuts'
  own pinned title-ID shortcuts landing in VoltCap (PinShortcutActivity) - a QA-handheld check.
