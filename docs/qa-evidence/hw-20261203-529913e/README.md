# Hardware QA 3 Dec 2026: 812 re-run (529913e) + the 814 Classic alignment (fb4376f)

**Label: QA** (isolated QA app `com.shelf.launcher.qa`, LEVEL 1). Not production evidence.

## Setup
- **Builds:**
  - **812:** ledger `qa-812-529913e`, APK `voltcap-qa-529913e.apk`, SHA-256 `72db42b6...`, from `claude/qa-apk-pins` / `release-qa-529913e/`.
  - **814:** APK `voltcap-qa-fb4376f.apk`, SHA-256 `3f1f63e4...`, CI run 47113147409, pinned at `release-qa-fb4376f/`.
    - 814 is 812 plus the shared content inset only (HomeInset.kt).
  - Both are 0.7.1-qa, versionCode 82, signer 4d133dde. guard.js check-apk allowed both; both were installed with the guarded `install_apk`.
- **Devices (USB, guard check-target PASS):** KONKR `BW0306N230000845` (960x640, density 1.5) and RP Classic `MC94516AQF091001112`.
  - The Thor was not connected.
- **Production:** Voltcap vc81 was unchanged on both devices before and after every run (read-only check). It was never launched or pressed.
- **Input labels:**
  - **INJECTED** = `adb shell input` keys (gamepad source), taps and swipes.
  - **HOOKS** = `voltcap_test_*` intents to the QA app.
  - No physical controller was used. Physical-controller items are NOT TESTED.
- **Waking:** the display was woken with KEYCODE_WAKEUP when it slept (owner OK, 3 Dec).
- **Restore:** QA settings were restored through the Features snapshot after each script.
- Only exit 0 / PASS counts.
- PNG originals are listed in `ORIGINALS.sha256`; chosen frames are JPGs in `frames/`.

## 812 re-run (`s1konkr13c`, `s2rpc13b`: `sb2run.sh ... "core core2 extra all1 all2 pop13"`, PYTHON set - D493)

### Suite results
| Check | KONKR | RP Classic |
|---|---|---|
| Stills complete / fresh (runcheck) | PASS, every suite | PASS, every suite |
| Status Bar 2.0 fit (statuscheck) | PASS, every suite | PASS, every suite |
| Clashes (clashcheck) | core / all2 PASS. core2 / all1 only Timeline x1.3 'Never played' sliding in 118 of 129 px (**D490**) | core / extra PASS. core2 / all1 / all2: D491 (app) and D492 (grader), see below |
| Home text cut x1.3 (homecut) | PASS, every suite | core / extra / all2 PASS. core2 / all1 flag only peeking, edge-cut tiles and 10 px wrap rounding (**D492**, checked by eye) |
| Popup gate x1.3 (pop13) | - | **PASS**, 6 / 6 batches (53 layouts). Badges PASS b1, b2, b4, b5; b3 and b6 have no two-badge tile (exit 3) |

### Defects named in the master request
| Defect | Result |
|---|---|
| D459 Cover details | PASS (RP Classic) |
| D464 Pocket Classic 'Achievements' | PASS (RP Classic) |
| D465 Pocket Ribbon date | PASS (RP Classic) |
| D466 Pocket Quest strip | x1.0 PASS: the selected chip wraps to two lines and is whole. **x1.3 FAIL (new D498):** after R2 x8 the selected 'Sega Mega Drive / Genesis' needs 393 px, the strip room is 316 px and the chip shows 253 px, reading 'Sega Mega Dr' (`rp814/strip812_x13/pq_x13_R2_8.json`, `frames/d466_rpc.jpg`) |
| D467 Resume 'Achievements' at x1.3 | PASS |
| D477 Resume category name once | PASS |
| D445 no-art plates | KONKR homecut 0. RP Classic only peeking tiles (D492) |
| D452 preview = home | PASS (KONKR, HOOKS) |
| D455 RIGHT on the last chip stays in the card | PASS (KONKR, INJECTED) |
| D252 first D-pad press after a touch | PASS (KONKR, INJECTED) |
| HW-32 alignment kept across a restart | PASS (KONKR, HOOKS) |
| **D485** search hit, then RIGHT | **FAIL** (KONKR, INJECTED): the focus stays on the off-screen back arrow; RIGHT goes to the Achievements tab |
| **D486** Settings card column | **Still a defect.** Recorded, not graded: DOWN from 'Hidden' goes UP to 'Buttons on the wide capsule' |
| **D456** reveal keeps the battery % | **Partly FAIL**, see below |
| D473 crowded trophy contrast | PASS by eye. Dark on a pale pill: Airy, Magazine, Box, Twin Desk. White on grey: Memory Card (`frames/d473_d487.jpg`) |
| D487 Pocket camera header at x1.3 crowded | PASS by eye. 'CAMERA No.018' is whole |
| D488 Library wrap | **PASS** (RP Classic x1.0, INJECTED, 3 tries) - see the 814 checks below |
| D489 Live strip | **PASS** (RP Classic x1.0 / x1.3 / crowded) - see the 814 checks below |

**D456 detail:**
- **Bar:** keeps "68%" and adds the points (3508) when revealed, at x1.0 and x1.3 (RP Classic).
- **Arcade:** drops the % when revealed, at x1.0 and x1.3 (RP Classic, `frames/d456_rpc.jpg`) and x1.3 (KONKR). The points are dropped too, so "% before points" holds, but the % is lost.
- The reveal was triggered with HOOKS (`pads=1`), not a real controller connect.

## 814 Classic alignment (`align814/`, `sb2run.sh ... "all1"` on the 814 build)
`tools/qa/tools/aligncheck.py` compares the text column with the first card:

| Device | Scale | 812 | 814 |
|---|---|---|---|
| KONKR | x1.0 | title 24 px, card 9 px: **10.0 dp apart** | 24 / 24 px: **0.0 dp** |
| KONKR | x1.3 | 28 / 10 px: **12.0 dp** | 28 / 28 px: **0.0 dp** |
| KONKR | x1.3 crowded | 28 / 10 px: **12.0 dp** | 28 / 28 px: **0.0 dp** |
| RP Classic | x1.0 | 32 / 12 px: **10.0 dp** | 32 / 32 px: **0.0 dp** |
| RP Classic | x1.3 | 37 / 14 px: **11.5 dp** | 37 / 37 px: **0.0 dp** |
| RP Classic | x1.3 crowded | 37 / 14 px: **11.5 dp** | 37 / 37 px: **0.0 dp** |

- **Frames:** `frames/D495_*_CLASSIC_*.jpg` and `frames/align814_rpc.jpg` (812 on top, 814 below).
  - The title, the 'All' pill, Play and the focused card share one edge.
  - The strip has room above the card.
- **No new regression on 814:**
  - KONKR: clashcheck is the same as 812 (only D490), homecut PASS, statuscheck PASS.
  - RP Classic: Classic itself is clean. The other flags are the D491 / D492 classes on a different focused game.
- **Audit of the other layouts (the same tool on every 814 dump; D496):**
  - Hub: 6.5-12 dp.
  - Bar: 4-4.7 dp.
  - Hero tiles: 2.7-5.5 dp.
  - Live, Resume and Library: 0-1 dp.
  - Channel's centred grid sits 10.7-13.5 dp off its 'All games' pill. That is a different structure, logged under D496 for the owner.

## Interaction checks on the RP Classic (814 build, `rp814/`, INJECTED keys / swipes)
- **Library strip (D472 / D488), x1.0 / x1.3 / crowded, R2 x22 and L2 x22:**
  - The selected tab is whole after every press, with no +N counters and nothing under the status cluster (`stripgrade.txt`).
  - Touch swipe x1.0 moved 1149 px; crowded x1.3 moved 1113 px on the first run and 0 px on the second (not reproduced, INFRA).
  - Wrap from 'Xbox 360' to 'All': 'All' is whole in the first dump, about 0.2 s after R2, in 3 / 3 tries.
  - Frame profile of the wrap (gfxinfo framestats): the longest frame was 37 / 91 / 58 ms. 812 recorded 433 ms.
- **Settings strip (D475):** every press PASS.
  - After a touch swipe the dump reports no focused tab (Android touch mode).
  - The first D-pad press after a touch is D252, PASS on the KONKR. Logged as a grader expectation, not an app defect.
- **Live / Stacks / Spotlight strips (D489 / D475):**
  - stripgrade2: 8 / 8 PASS at x1.0 and 16 / 16 PASS at x1.3 and crowded x1.3.
  - End frames: after R2 x8 the selected 'Sega Mega Drive / Genesis' is whole and on screen; L2 x8 returns to 'All' (`frames/d489_*.jpg`).
- **Observation for the owner:** in the crowded x1.3 frame (fake battery 14 %), Live's bar shows the battery icon without the %, while the trophy and bell counts stay.

## NOT TESTED
- The Thor (not connected).
- Physical-controller items: HW-41 reveal on a real connect, the Select hotkey on a pad, the Settings card with a pad.
- D67 big logo.
- Owner glances.
