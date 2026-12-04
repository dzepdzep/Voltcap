# Hardware QA 2 Dec 2026: R0 re-run on the 806 build (8e8b677) - Status Bar 2.0 is the status bar

**Label: QA** (isolated QA app `com.shelf.launcher.qa`, LEVEL 1). Not production evidence.
- **Build:** ledger `qa-806-8e8b677`, APK `voltcap-qa-8e8b677.apk` (0.7.1-qa, versionCode 82), SHA-256 `dc147014...`.
  - Taken from `claude/qa-apk-pins` / `release-qa-8e8b677/`; the hash matched and guard.js check-apk allowed it.
  - The PC checked out `a047c088` (the packet's commit).
- **Devices (USB, guard check-target PASS):** KONKR `BW0306N230000845`, RP Classic `MC94516AQF091001112`, both via the guarded `install_apk`.
  - **Thor `3140972f` was not connected: R3 NOT TESTED.**
  - A Retroid Pocket Flip 2 was connected but not touched (not in the packet).
- **Production vc81 was unchanged on both** (sb2run "production app unchanged" PASS). It was never launched or pressed.
- **RP Classic, first attempt blocked (`s2rpc10_blocked/`):** Android's "Use USB for" dialog (D423) held the focus, so every suite stopped at its fresh start with nothing pressed.
  - Under the owner's standing OK for the taps a run needs, Claude tapped only **CANCEL**. No setting changed: it stays "No data transfer".
  - The QA app then had the focus and the run was restarted with the same command.
- **Commands (the packet's):**
  - `sb2run.sh BW0306N230000845 s1konkr10 "prefs806 core extra all1 all2 fill long271"`
  - `sb2run.sh MC94516AQF091001112 s2rpc10 "prefs806 core extra fill pop13"`
  - The driver `run3.sh` only adds a guard check and `am start` of the QA package before the run, plus KEYCODE_WAKEUP while the display sleeps.
- Only exit 0 / PASS counts. Both runs ended with FAIL lines (below).

## Against the packet's "What the re-run must show"
| Item | KONKR (s1konkr10) | RP Classic (s2rpc10) |
|---|---|---|
| Settings migration `prefs806` | **PASS** | **PASS** |
| Stills (runcheck) | **PASS** core 38, core2 36, extra 22, all1 86, all2 88 | **PASS** core 38, core2 36, extra 22 |
| statuscheck (2.0 the only bar) | core 94 / 96, core2 92 / 96, **extra PASS**, all1 215 / 219, all2 223 / 225 - **only the known suspects**: D411 Night watermark ('ALL' under the avatar) and D410 Library | core 93 / 96 (**D411 Night only**), **core2 PASS, extra PASS** |
| homecut x1.3 | core 21 / 23, core2 22 / 24, **extra PASS**, all1 49 / 55, **all2 PASS** - **FAIL: D445** (no-art plate names: the focused tile on Bar, Hero tiles, Channel; Channel 'Pokemon Emerald') | **core PASS, core2 PASS**; extra 10 / 12 - **FAIL: D446** (Green core header 'GAME BOY' slides, 159 of 172 px) |
| Channel with its own bar (`CHAN_bar_on_*`) | statuscheck PASS; **homecut FAIL (D445)**. Owner glance: corner cluster, grid starts under it - frame `frames/*CHAN_bar_on_x13*` | **statuscheck + homecut PASS** |
| Popup gate x1.3 with the new bar | - | **51 / 53**: **FAIL D449** Arcade (cabinet screen lines over each other), **D450** Bubbles (the status bar's controller touch target 51 x 41 px < 48). Badges PASS b1-b5, b6 NOT TESTED (no tile with two badges) |
| Fill | **6 / 6 PASS** | **6 / 6 PASS** |
| A6 / D271 long names (`long271`, x1.3) | batch 1 **6 / 7** - **FAIL D447** Night window (MAKER's value off the visible facts); batch 2 **5 / 6** - **FAIL D448** Storage window ('Save sync is not set up' 0 x 0 px) | - |
| Thor (R3) | NOT TESTED - not connected | |
| Twin icons badgecheck (core / extra / all*) | NOT TESTED - no tile with two badges (as every run) | NOT TESTED (same) |

## Findings (defects.json)
- **D445 (KONKR x1.3, homecut's 800 plate rule):** no-art name plates not whole.
  - Mostly the **focused** game's tile, 'Shadow Of The Colossus', on Bar (90 of 270 px), Hero tiles (85 of 270) and Channel with its bar (184 of 270). Its full name is whole beside it, in the name pill and the big title.
  - Also Channel's unfocused 'Pokemon Emerald' (177 of 196 px).
  - Owner decision: the grader exempts a focused tile whose name is shown whole, or those tiles get more room. The RP Classic passes the same layouts.
- **D446 (RP Classic x1.3, Green core GAMES):** the header's category 'GAME BOY' slides (159 of 172 px).
  - The header row is laid out exactly as on 803, where the same text was condensed and passed (172 / 172, `hw-20261201-b586656/gchdr/`): same positions for the back key, path, count and keys.
  - TrackedFitText's choice differs although 806 didn't touch FitText.kt. Cause not found - needs the cloud.
- **D447 (KONKR x1.3, long names):** Night window - the facts column is scrolled so MAKER's value '—' is off the visible part (popclip geometry).
- **D448 (KONKR x1.3, long names):** Storage window - 'Save sync is not set up' gets no room (0 x 0 px) with a very long name. The D430 class.
- **D449 (RP Classic x1.3):** Arcade home - the cabinet screen's pixel lines 'THE COLOSSUS' and 'PLAYSTATION 2' drawn over each other (popclip readability).
  - This run had Arcade on the PS2 category; whether 806 caused it is not proven.
- **D450 (RP Classic x1.3, new with 806):** Bubbles window - the status bar's controller item ("Retroid Pocket Controller") is a touch target of 51 x 41 px, under 24 dp.
  - Status Bar 2.0 is now always on, so its controller item shows in windows too.

## Files
- `s1konkr10/`, `s2rpc10/`, `s2rpc10_blocked/`: RESULT.txt, grader verdicts, QaClip dumps, manifests, logs, the Fill MP4s (re-encoded).
- `frames/`: the frames named above.
- `ORIGINALS.sha256`: the original PNG / MP4 hashes. The PNGs stay on the owner's PC (`qa-out/`).
- `run3.sh`: the session driver.
