# Hardware QA 1 Dec 2026: S1 / S2 re-run 2 on the frozen 798 build (ca32d9a)

**Label: QA** (isolated QA app `com.shelf.launcher.qa`, LEVEL 1). This is not production evidence.
- **Build:** ledger `qa-798-ca32d9a`, APK `voltcap-qa-ca32d9a.apk`, SHA-256 `3aecdf4669b612715551cb7d42af403a3a3aaf72fcc6fcbf55aa8d26c879b54d`.
  It was taken from `claude/qa-apk-pins` / `release-qa-ca32d9a/`, and the hash matched before install. Tools: `ca32d9a` checked out detached (packet).
- **Devices (USB, guard check-target PASS):** KONKR GT78 `BW0306N230000845` (S1) and RP Classic `MC94516AQF091001112` (S2).
  - The Retroid Pocket Flip 2 (`2037b27d`) was also connected. It was not touched (out of scope).
  - RP Nova `d3641c41` was not connected: NOT TESTED.
- **Install:** guarded `install_apk` on both devices.
- **Production `com.shelf.launcher` vc81 was unchanged** (sb2run "production app unchanged" PASS on every run; KONKR last update 2026-11-26 08:21:41,
  RP Classic 2026-11-27 10:53:40). It was never launched or pressed. Android showed it as the home app twice after the QA app crashed (D441, below):
  the guards stopped with nothing pressed, and the next suite brought the QA app back with `am start` of the QA package only.
- **QA settings:** restored after every suite (restore verify `OK`, owner snapshot `diff=0`). The QA app was left in front on both devices.
- **Session:** local PC hardware session, 12:11-14:57. `cmd package compile` was used on `com.shelf.launcher.qa` only (owner-approved D439 A/B).
- Only exit 0 / PASS counts. INFRA and NOT TESTED are named.

## Commands (the packet's)
- KONKR: `sb2run.sh BW0306N230000845 s1konkr3 "core extra pages fill cold"`, then `s1konkr3_53 "all1 all2"`; `pages` re-run once as
  `s1konkr3_pages` (the first x1.3 walk was NOT TESTED: "dump missing: POCKET_CLASSIC_trophies").
- RP Classic: `sb2run.sh MC94516AQF091001112 s2rpc3 "core extra pages fill pop13 pop10 d64 cold"`, then the D439 A/B step 2 as `s2rpcA cold`.
- Driver: `run3.sh` (one sb2run per device; a guard check and `am start` of the QA package before; `KEYCODE_WAKEUP` only while the display
  is asleep - the KONKR's screen timeout is 60 s; a lock so the two devices' `pushqa` never overlap).

## Results against the packet's "What the re-run must show"
| Item | Result |
|---|---|
| D414 Bar small tiles x1.3 (RP Classic) | **PASS** - homecut on `core` fails only Hero; BAR *_x13 whole (`findings/D414_bar_x13_ok_RPC.jpg`). KONKR PASS too |
| D418 Twin icons tile name | **FAIL (by eye)** - KONKR all1 x1.3 no-art tiles 'Mario K', 'Pokem', 'Shadow' cut at the tile edge; homecut does not grade tile names (D442). badgecheck NOT TESTED on every run (no tile with two badges) |
| D421 Pocket camera ORDER key | KONKR: `pages` **PASS x1.0 + x1.3** (re-run), 'ORDER SET' whole on one line (`findings/D421_camera_x13_order_set_whole_KONKR.jpg`); the 'Synthetic fixture (QA' entry line still cut at the right. **RP Classic: NOT TESTED - the Pocket camera pages crash the QA app (D441)** at x1.0 and x1.3 |
| D422 Green core menu label / sub | **NOT TESTED** - the suites now open Green core on GAMES (D408), so the MENU page is no longer captured; `extra` / `all2` homecut PASS is the GAMES page. Owner glance at x1.0 also open |
| D436 Hero side list | **FAIL on both** - homecut core: KONKR 'Pokemo / n Silver' (off_x13, on_x13, on_x13c; also all1), RP Classic 'EarthBound', 'Metroid Fusion'; 'Hedgehog' still runs under the 3DS chip (KONKR) |
| D437 Terminal row (RP Classic x1.3) | **PASS** - homecut `core2` 33 / 33 (`findings/D437_terminal_x13_ok_RPC.jpg`) |
| D408 Green core GAMES header with 2.0 | **x1.0 PASS** - statuscheck `extra` PASS on both; the header (ALL n / 34, L2 / R2 / SORT / SEARCH) clear of the cluster, DETAILS whole. **x1.3 still cut** (both devices, today's bar too): 'SELECTED TITL', 'PLAYSTA' / 'OTHER A', 'DETAI', and 'ALL' clipped (RP Classic) - homecut / statuscheck do not flag it (D442) |
| D438 statuscheck | **PASS** - Bubbles on_x13c (all2) no longer called cut; all2 statuscheck fails only the known Night avatar |
| D440b core split | **PASS** - RP Classic core 60 / 60 + core2 55 / 55 stills, no 15-minute cap SKIP |
| D439 cold start (RP Classic) | `cold`: 1831 / 1879 / 1819 ms, ART `run-from-apk`. Runbook step 2 (compile the QA package, `speed-profile` -> `verify`, no profile yet): **1315 / 1273 / 1277 ms** = the 93473b9 baseline (1271-1291). **D439 = the fresh install's compile state, not the app** - step 3 not needed. KONKR 430 / 421 / 400 ms (`speed-profile`). Stall stacks: `*_cold*_qa.txt` |
| D433 Hub (x1.0) | **PASS** - pop10 batch 2 popclip + badges PASS (Hub included) |
| D434 Consoles (x1.0) | badgecheck still FAILs (CONSOLE over 'Other apps' / '0 games', PROGRESS over 'Android games') - **an artefact by the frame**: the boxes belong to the dimmed Consoles home behind the "Choose a category" screen (`findings/D434_consoles_x10_badgecheck_artefact_RPC.jpg`) |
| D424 regression | **PASS** - runcheck PASS on every stills suite (core, core2, extra, all1, all2, d64) |
| Popup gate (RP Classic) | **x1.3 53 / 53 PASS** (batch 1 graded INFRA "unknown build" at first - the ca32d9a checkout has no ledger row for its own APK, D443; re-graded with the freeze commit's builds.json: 10 / 10 PASS, `s2rpc3_popx13b1_popclip_regrade.*`). **x1.0 53 / 53 PASS.** Badges PASS b1-b5 x1.3, b1, b2, b4, b5 x1.0; b3 x1.0 = D434; b6 NOT TESTED both |
| HW-31 Fill | **6 / 6 PASS** on both (KONKR 32 games, RP Classic 34) |
| HW-41 statuscheck | KONKR core 94 / 96, core2 84 / 87, extra PASS, all1 207 / 210, all2 217 / 219; RP Classic core 94 / 96, core2 84 / 87, extra PASS, d64 PASS. Remaining FAILs are the known Library (D410) and Night avatar 'ALL' (as on 93473b9 / fdc18e5), unchanged |
| 2.0 glide (Bar, RP Classic) | 93 frames, 10.75 % janky, 90th 34 ms - same sample size as fdc18e5 (D440c, explained: not comparable with 533 frames) |
| D64 | INCONCLUSIVE again (2 / 4 frames on vs off: no gameplay clip in the fixture) |

## New
- **D441 (high, app): the QA app crashes on the Pocket camera pages (RP Classic x1.0 and x1.3).**
  - `java.lang.IllegalArgumentException: Cannot coerce value to an empty range: maximum 0 is less than minimum 1` at `WinPagesCameraKt.cameraMeterCells`.
  - In this build `cameraMeterCells` ends with `(e * cells / total).coerceIn(1, cells - 1)`. That throws when the meter has room for exactly one cell and the game is partly earned (Tetris 4 / 10).
  - The 797 ORDER-key fix (D421) made the meter shorter, so on the RP Classic it gets exactly one cell. The KONKR's meter has several cells and does not crash.
  - What happened on the device: the crash dialog came up and Android showed the home app (the owner's Voltcap). winguard stopped "before R1" with nothing pressed.
  - Afterwards an invisible "Application Error: com.shelf.launcher.qa" window kept `mCurrentFocus` for about 1.5 h. It did not block the later guards.
  - Evidence: `findings/D441_*`, `s2rpc3/s2rpc3_pages*_p2grade.txt`, `s2rpc3/s2rpc3_pagesx10/log.txt`.
- **D442 (QA tooling): homecut misses cut text it should grade.** It missed the Green core GAMES page panel at x1.3 ('SELECTED TITL', 'DETAI') and the Twin icons no-art tile names (D418). homecut passed both.
- **D443 (QA tooling / process):**
  - The packet checks out ca32d9a, but this APK's ledger row (`qa-798-ca32d9a`) is only in the freeze commit 4681e40a. Every popclip grade is INFRA "installed APK ... is not in builds.json" until the ledger is updated.
  - coldsample's `art:` reads `status=error` from dumpsys's "[location is error]" line after the first sample.
  - The KONKR x1.3 pages walk lost its POCKET_CLASSIC_trophies dump once; the re-run passed.

## Owner review, 1 Dec (the files Claude sent; reviewed independently)
| Check | Owner's result | Limits / follow-up |
|---|---|---|
| 6 - today's status bar (2.0 OFF, x1.0) looks as before | **visual PASS on both devices**, subject to baseline equivalence | **Baseline equivalence (Claude, 799):** 50 / 52 layouts' x1.0 stills match fdc18e5 pixel for pixel below the status strip (`check6_baseline_equivalence.md`). The two that differ are Green core on both devices, because 798 moved its stills from the MENU to the GAMES page (D408), not a look change |
| 7 - Rental shop, Cardboard box, Game shelf (G1 / G2) | **PASS** - populated correctly | KONKR `s1konkr3_core_G_*.png` |
| 8 - Disc station chips (G4) | **PS2 → DVD-ROM and Android app → Disc View confirmed**; cartridge and PS1 to verify separately | **Done (Claude, 799, LEVEL 1, KONKR, QA hooks only):** Game Boy cartridge (Tetris) → "Game Boy · Disc View", PS1 (Final Fantasy VII) → "PlayStation · CD-ROM", PS2 → "PlayStation 2 · DVD-ROM", read from the app's own layout dump (`g4disc/`). Production unchanged; QA settings restored |
| 9 - Fill videos | **PASS by eye**: KONKR Classic, Dashboard, Side menu; RP Classic Classic, Side menu - the selection stays anchored, the games scroll | **RP Classic Dashboard was not in the set sent** - not reviewed by eye; its automated focuscheck PASS stands on its own (`s2rpc3_fill_DASH_fillon`). Sent with the owner checklist |

Still owner-only: D252, HW-41 controller parts, HW-32, D67 - prepared in `OWNER_CHECKS.md` (one prep command each, `tools/qa/tools/ownerprep.sh`). Not marked passed.

## Not tested (owner-only or not in the packet)
- D252 physical controller; HW-41 controller reveal, hotkey and Settings card; HW-32 alignment walk; D67 big logo.
- The off_x10 'looks as today' glance; watching the Fill videos; G4 Disc station chip; D422 owner glance (and its menu page, above).
- D421 on the RP Classic (blocked by D441); D418 badges (no tile with two badges); RP Nova.

## Files
- Per-run folders: RESULT.txt, grader verdicts, QaClip JSON dumps, manifests, logs, cold-start stall stacks, and the Fill MP4s (re-encoded).
- `contact/`: per-run contact sheets (58).
- `findings/`: the frames named in the defects (15).
- `*_console.txt` / `*_driver.txt`: the PC side.
- `ORIGINALS.sha256`: hashes of the original PNG / MP4. The original PNGs stay on the owner's PC (`qa-out/`), not in git.
