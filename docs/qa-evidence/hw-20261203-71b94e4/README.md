# Smart Artwork consolidated smoke, 3 Dec 2026: QA build 71b94e4 on the RP Classic

**Label: QA** (isolated QA app `com.shelf.launcher.qa`, LEVEL 1, HOOKS only: `voltcap_test_*` intents; no physical controller; the one key the
script may send is B to pass the "Who's playing?" picker while the QA app has the focus). Not production evidence.

- **Build:** `qa-816art-71b94e4` = `claude/smart-art-fallback` 71b94e44 (Smart Artwork f8a54d2 + the statusbar-2 stabilization 815 / 815b / 815c).
  APK SHA-256 `96fe28b3d3a700e200cd49f36360271e0deba052d5ee7ed8256d4c2fc7df3b1e`, signer 4d133dde, guard.js check-apk allowed, secret scan clean,
  pinned on `claude/qa-apk-pins` `release-qa-71b94e4/` (906d8e29). Installed with the guarded `install_apk`.
- **Device (USB):** RP Classic `MC94516AQF091001112`. KONKR not used for this smoke (its HW-34 passed on fd70684; the merge brings no art change).
- **Production:** Voltcap versionCode 81, last update 2026-11-27 10:53:40, identical before and after (`r38r_production_before_after.txt`).
- **Run:** `hw34run.sh ... r38r "AS_DESIGNED AUTOMATIC" real x10 "TILES HERO_TILES HUB" "Dolphin|Obtainium|Mario Kart 64|QA Case PS3"` with
  Dolphin and Obtainium added as library apps for the run and removed after. Missing artwork put back to AS_DESIGNED (snapshot OK).

## Results
| Check | Result |
|---|---|
| clashcheck on the 12 Automatic dumps | **PASS** (no overlap, no duplicate name) |
| hw34cmp As designed vs Automatic | 12 / 12 CHANGED (3.8-15.5 % of the screen): the intended difference, a visual decision, not a PASS |
| D500 (black cover-only Tiles) | holds: Tiles in Automatic show each game's titled plate, no black tile (`cmp_r38r_tiles_hero_hub.jpg`) |
| Real app icons (Dolphin, Obtainium) | sharp in both modes, unchanged by Automatic |
| Restore | Missing artwork back to AS_DESIGNED, library apps removed, preview off, snapshot OK |

**Observation (suspect, D503):** Hero tiles with 'QA Case PS3' focused: the hero banner shows "PlayStation 3 · Never played" but no title,
in BOTH modes, and the dump has no title node either. Mario Kart 64 / Dolphin have the title. Most likely the title's rise-in at capture
time; not caused by Smart Artwork (identical in As designed). Not verified.

## Gallery
`gallery/HW34_RP_Classic_qa_71b94e4_r38r_part1.html` (1.0 MB, self-contained): one row per shot, As designed | Automatic.
The band cases (wide / landscape covers) are in `../hw-20261203-7e13c9d/gallery/HW34_RP_Classic_qa_7e13c9d_r36w_part1.html`.

## NOT TESTED
- x1.3 and the remaining layouts on 71b94e4 (passed on 7e13c9d / f8a54d2; the merge touches no art code). Physical controller. Thor / second screen.
