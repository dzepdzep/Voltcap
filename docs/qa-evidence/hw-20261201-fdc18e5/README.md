# Hardware QA 1 Dec 2026: S1 / S2 re-run on the 796 build (fdc18e5)

**Label: QA** (isolated QA app `com.shelf.launcher.qa`, LEVEL 1). This is not production evidence.
- **Build:** ledger `qa-796-fdc18e5`, APK `voltcap-qa-fdc18e5.apk`, SHA-256 `fc86cc9b6791342be4e5797ddaddc6e316825efa8345b59ddfa418cd01c4b1e4`. It was taken from `claude/qa-apk-pins` / `release-qa-fdc18e5/`, and the hash matched before install.
- **Devices (USB, guard check-target PASS):** KONKR GT78 `BW0306N230000845` (S1) and RP Classic `MC94516AQF091001112` (S2).
  - The Retroid Pocket Flip 2 (`2037b27d`) was also connected. It was not touched (out of scope).
  - RP Nova `d3641c41` was not connected: NOT TESTED.
- **Install:** guarded `install_apk` on both devices.
- **Production `com.shelf.launcher` vc81 was unchanged** after every run: KONKR last update 2026-11-26 08:21:41, RP Classic 2026-11-27 10:53:40. It was never launched or pressed.
- **QA settings:** restored after every suite (owner snapshot verify `OK`). The QA app was left in front on both devices.
- **Session:** local PC hardware session, 07:56-10:10.
- Only exit 0 / PASS counts. INFRA and NOT TESTED are named.

## Before the valid runs: QA tooling defect D435 (fixed locally)
The 796 `qafresh.sh` (the D425 fix) raced the app's start:
1. The first attempt read `mCurrentFocus` while it was still null right after the picker mark. Every suite aborted as "display asleep" / "nothing (asleep?)", with nothing pressed (`aborted_attempts/`).
2. The second attempt hit a different race. A fresh start writes HOME at ~1 s and opens "Who's playing?" at ~3 s. `qafresh` saw HOME and pressed nothing, so the whole KONKR core suite was taken on the picker (runcheck 115 SKIP, `aborted_attempts/s1konkr2_core_core_runcheck.txt`, `findings/D435_*.jpg`).

**Fix (797, `tools/qa/device/qafresh.sh`):**
- wait up to 5 s for the QA window's focus;
- HOME must then hold 6 s before the one guarded B.

Every suite below started on HOME. The QA selftest could not be completed on Windows (D440), so the cloud must run `test_qa.py`.

## Results
| Item | S1 KONKR | S2 RP Classic |
|---|---|---|
| Stills (runcheck, every dump shows its own layout - **D424 fixed**) | core 115/115, extra 30/30, all1 135/135, all2 140/140 | core **108/115** (7 SKIP at the 15-min cap, D440), extra 30/30, d64 10/10 |
| **A4 / D342 homecut x1.3** | core 64/67, extra 16/16, all1 76/79, **all2 82/82**. **Arcade (D412), Cardboard box (D413), Resume (D415), Bubbles (D416), Art library + Card binder (D417) PASS.** New FAIL: **Hero** 'Pokemo / n Silver' (D436) | core 55/64: **Arcade + Box PASS**. **Bar still FAIL** 'Mario / Kart' cut (D414). New: **Hero** 'EarthBound', 'Metroid Fusion' (D436); **Terminal** 'FINAL FANTASY VII (DISC 1' cut (D437). extra 13/16: **Green core menu 'SETTING' / 'SYSTEM CONFIGURAT' cut** (D422) |
| A3 statuscheck (2.0) | core 177/183, extra 45/45, all1 206/210, all2 216/220. Library (D410, as before + small avatar overlap), Night avatar 'ALL' (as before). **D409 Bubbles crowded: cluster drawn 0.87x and whole = fixed** (statuscheck false FAIL, D438) | core 176/181 (Library D410, Night avatar), extra 45/45. **D408 NOT TESTED:** Green core opened on its MENU page, not GAMES |
| D418 Twin icons | badges NOT TESTED (no tile with two badges); **tile name 'Pokem' still cut by eye** | badges NOT TESTED (core cap) |
| HW-30 pages (p2grade, D426 fixed) | PASS x1.0 + x1.3 | PASS x1.0 + x1.3, **but D421 ORDER key now 'ORDE / R / SET' (word broken)**; 'Synthetic fixt' entry still cut |
| HW-31 Fill (focuscheck) | **6/6 PASS** (32 games) | **6/6 PASS** (34 games) |
| **HW-18 popup gate x1.3** | - | **53 / 53 PASS** (batches 10/10/10/10/10/3; badgecheck PASS b1-b5, b6 NOT TESTED). **D419 Grid, D420 Side + Cube, D430 Box + Panels, D431 Cinema fixed** |
| D422 | - | Magazine score box whole (PASS by eye); Green core menu FAIL (above) |
| D24 cold start | 420 / 441 / 400 ms (was 397-416) | **1837 / 1852 / 1839 and 1814 / 1856 / 1850 ms** (10-12 stalls; was 1271-1291). **+45 %, not thermal (battery 24 C) - D439** |
| D64 | - | INCONCLUSIVE again (no gameplay clip in the fixture) |
| 2.0 glide pacing (Bar) | - | 93 frames, 10.75 % janky, 90th 42 ms (was 533 frames, 1.69 %). Not like-for-like; repeat (D440) |
| D433 Hub x1.0 | - | NOT TESTED (fix is in a71d0948, after this build; pop10 not in the packet) |

## Not tested (owner away or not in the packet)
- D252 physical controller.
- HW-41 controller reveal, hotkey and Settings card.
- HW-32 alignment walk.
- D67 big logo.
- The off_x10 'looks as today' glance and watching the Fill videos (`s1konkr2_fill/`, `s2rpc2_fill/`).
- The rest of D421 and D410 / D411: owner glance at `contact/`.
- HW-35 Night SNES tag, the D407 60 fps clip, and the HW-33 10 s caption watch.
- The x1.0 popup gate (pop10).
- RP Nova.

## Files
- Per-run folders: RESULT.txt, grader verdicts, QaClip JSON dumps, manifests, logs, and the Fill MP4s (re-encoded).
- `contact/`: per-run contact sheets.
- `findings/`: the frames named in the defects.
- `aborted_attempts/`: the D435 consoles.
- `*_console.txt` / `*_driver.txt`: the PC side.
- `ORIGINALS.sha256`: hashes of the original PNG / MP4. The per-still JPEGs and original PNGs stay on the owner's PC (`qa-out/`), not in git.
- The session driver (scratchpad, not a repo tool) is `scripts/rerun.sh`. It runs one `sb2run` per suite and does these things:
  - a guard check before each suite;
  - an `am start` of the QA package before each suite;
  - a wake while the display is asleep, until `qafresh` has run (the KONKR's screen timeout is 60 s);
  - a lock so the two devices' `pushqa` runs never overlap.
