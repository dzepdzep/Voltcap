# Hardware QA 2 Dec 2026: R0b re-run on the 808 build (8baf13a) + the owner checks automated

**Label: QA** (isolated QA app `com.shelf.launcher.qa`, LEVEL 1). Not production evidence.
- **Build:** ledger `qa-808-8baf13a`, APK `voltcap-qa-8baf13a.apk` (0.7.1-qa, versionCode 82), SHA-256 `d81bd3b5...`.
  - Taken from `claude/qa-apk-pins` / `release-qa-8baf13a/`; the hash matched and guard.js check-apk allowed it.
  - The PC checked out `cb4aed61` (the packet's commit).
- **Devices (USB, guard check-target PASS):** KONKR `BW0306N230000845`, RP Classic `MC94516AQF091001112`, both via the guarded `install_apk`.
  - **Thor `3140972f` was not connected: R3 NOT TESTED.**
  - A Retroid Pocket Flip 2 was connected but not touched.
- **Production vc81 was unchanged on both** (sb2run "production app unchanged" PASS; `pm list packages` after the owner checks). It was never launched or pressed.
- **Commands (the packet's):**
  - `sb2run.sh BW0306N230000845 s1konkr11 "core extra all1 all2 long271"`
  - `sb2run.sh MC94516AQF091001112 s2rpc11 "core extra pop13"`
  - The driver `run3.sh` only adds a guard check, `am start` of the QA package and KEYCODE_WAKEUP while the display sleeps.
- Only exit 0 / PASS counts.

## Against the packet's "What the re-run must show"
| Finding | Pass when | Result |
|---|---|---|
| D450 status bar tap target | RP Classic `pop13` 53 / 53 + badges | **PASS** - 6 batches 53 / 53 (Bubbles 12 / 12 grades); badges PASS b1-b5, b6 NOT TESTED (no tile with two badges, as every run) |
| D445 no-art plates | KONKR core / core2 / all1 homecut PASS | **KONKR PASS** (core 23 / 23, core2 24 / 24, extra 12 / 12, all1 55 / 55, all2 56 / 56). **RP Classic core 21 / 23 FAIL** - a new instance, below |
| D446 Green core header | RP Classic `extra` homecut PASS | **PASS** 12 / 12 (core2 24 / 24 too) |
| D447 Night window | KONKR long271 batch 1 PASS | **PASS** 7 / 7 |
| D448 Storage window | KONKR long271 batch 2 PASS | **FAIL** 5 / 6 - 'Save sync is not set up' cut by 18 px (41 tall, 23 shown) |
| D449 Arcade tube lines | RP Classic pop13 Arcade PASS + owner glance | **PASS** (batch 2); owner glance still open |
| Stills / statuscheck unchanged | only D410 / D411 | **PASS** stills on every suite. statuscheck: KONKR core 94 / 96, core2 93 / 96, all1 216 / 219, all2 223 / 225, **extra PASS**; RP Classic core 94 / 96, **core2 + extra PASS** - only D410 Library and D411 Night |
| Thor (R3) | | NOT TESTED - not connected |

## The new D445 instance (RP Classic, Bar x1.3)
- The unfocused no-art tile 'WWE SmackDown' is one line 202 px wide, clipped to 101 px ("WWE Sm"). 'Super Metroid' and 'Chrono Trigger' wrap.
  - The plate does not wrap or shrink a name whose second word alone is too wide.
- The 806 pass on the RP Classic was on the Game Boy category (1 game); this run had All (34 games). **New coverage, not a proven regression.**
- Frame `frames/D445_rpc_BAR_on_x13_WWE_plate.jpg`; `s2rpc11/s2rpc11_core_homecut.txt`.

## Owner checks, automated (OWNER_CHECKS.md 1-5)
| Check | Device | How | Result |
|---|---|---|---|
| D252 first D-pad press after a touch | KONKR | tap, then one D-pad press as a gamepad source, 3 rounds x LEFT / RIGHT | **PASS 6 / 6** (`oc808_konkr/d252/trials.txt`) |
| 1. Reveal (HW-41) | KONKR | fake controller connect / disconnect (`voltcap_test_status pads=1` / off), QaClip width + video, Arcade / Case flow / Night / Bar | **PASS x4** - e.g. Arcade 349 px -> 504 at +1 s and +3 s -> 349 at +7 s; unplug peeks too; about 15 frames per glide, no black frame (`oc808_konkr/hw41/`) |
| 2. Hotkey | RP Classic | Settings > Controls > Hotkeys with the D-pad: slot 5 = Select + B -> "Show the whole status bar"; `input keycombination` Select + B on Arcade | **PASS** - 446 px -> 628 for about 4 s, then 446; nothing else opened (screen stayed HOME); only slot 5 changed in the settings dump (`oc808_rpc/hk/hk_*.extract.json`, `frames/hotkey_*`). Unbound again by the snapshot restore |
| 3. Settings card | KONKR | D-pad only: Settings > Home > Extras > "Status bar 2.0 on <layout>" | **PASS** - focus on the first chip, every chip reached, B leaves. UX findings D454 / D455 |
| HW-32 alignment | KONKR | Settings > Home > Name & logo > Alignment, every choice; Only this layout on Classic; restart | **PASS** - the preview follows; Tile home stays As designed; restart keeps the choices; cleaned up. Findings D452 (preview vs home on Classic, first-game-wide), D453 (search) |
| 4. D67 big logo | RP Classic | `CLASSIC=logo` placed low (0.04, 0.78) at 2x via voltcap_test_pref; Edit Home open / discard | **PASS** - in Edit Home it shows as placed (low, over the row); on the home it is drawn smaller and lifted to about y 265-320 px, clear of the info block and the games row (`frames/D67_*`). Exact previous values back by the snapshot restore |
| 5. Dashboard Fill video (806) | RP Classic | Claude's frame review of `s2rpc3_fill_DASH_fillon.mp4` | **PASS** - the highlight stays put and the games slide; never a jump back. Suspect D451: some no-art tiles show no name for 3 s or more (`frames/dash_fill_806_*`) |

- **Restore:** `ownerprep.sh <serial> restore` on both. The snapshot check reads OK; qa_nolaunch removed; the QA app in front.
  - On the RP Classic the QA app's appearance file is back to the 15 keys it had at the start (everything else default).
- **Not automatable:** a real physical controller plugged in or out (the hook drives the same reveal logic, not Android's input-device detection) - an optional 30 s owner spot check.

## Status Bar 2.0 gallery (all 53 layouts)
- `gallery/sheet_00_D410_D411.jpg`: Library and Night on both devices, x1.0 / x1.3 / crowded, with the statuscheck verdict under each frame.
- `gallery/sheet_KONKR_01..09.jpg` (53 layouts + Channel with its own bar) and `gallery/sheet_RPClassic_01..05.jpg` (core / core2 / extra layouts).
- The self-contained `gallery.html` (8.6 MB, SHA-256 `58792a95...`) stays on the owner's PC (`qa-out/gal808/`); it was sent to the owner.
- **Claude's look at D410 / D411:** clean.
  - Library: the words statuscheck counts under the clock (hidden tabs) are not drawn.
  - Night: the picture sits on the decorative 'ALL' watermark only.
  - Both look like grader false alarms. **Owner design approval asked.**

## New findings (defects.json)
- **D451** (suspect): Dashboard Fill - some unfocused no-art tiles have no name for 3+ s; the focused one never shows it on the tile.
- **D452:** the Alignment preview shows Right on Classic while the home keeps names at the start (first game wide).
- **D453:** Settings search has no Alignment entry.
- **D454:** the focus on an accent chip in the Status bar 2.0 card is hard to see.
- **D455:** RIGHT at the card's edge leaves into the Settings tab row.
- **D456** (suspect): the whole status bar on the RP Classic's Arcade replaces the battery % with the score.

## Files
- `s1konkr11/`, `s2rpc11/`: RESULT.txt, grader verdicts, QaClip dumps, manifests, logs.
- `oc808_konkr/`, `oc808_rpc/`: owner-check logs, QaClip dumps, videos (re-encoded).
  - The settings dumps are kept as extracts of the keys the checks touched (`*.extract.json`), not whole.
- `frames/`: the frames named above. `gallery/`: the contact sheets.
- `ORIGINALS.sha256`: the original PNG / MP4 hashes. The PNGs stay on the owner's PC (`qa-out/`).
