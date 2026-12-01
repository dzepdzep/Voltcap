# Hardware QA 1 Dec 2026: short targeted re-run on the 801 build (5dd805b)

**Label: QA** (isolated QA app `com.shelf.launcher.qa`, LEVEL 1). Not production evidence.
- **Build:** ledger `qa-801-5dd805b`, APK SHA-256 `224e324b...`. Pinned on `claude/qa-apk-pins` / `release-qa-5dd805b/`; the hash matched before install.
- **Devices (USB, guard check-target PASS):**
  - KONKR `BW0306N230000845` (S1) and RP Classic `MC94516AQF091001112` (S2), both via the guarded `install_apk`.
  - An Odin 2 Portal was also connected (USB + wireless). It was not touched (not in the packet).
- **Production vc81 was unchanged** on both (sb2run "production app unchanged" PASS). It was never launched or pressed.
  - After the pages walk stopped the QA app, Android showed its home app; the QA app was brought back with `am start` of the QA package only.
- **Packet:** `docs/claude/hw_handoffs/20261201-5dd805b.md`. Commands: `sb2run.sh <serial> s1konkr4|s2rpc4 "recheck pages"`.

## Results
| Item | KONKR (s1konkr4) | RP Classic (s2rpc4) |
|---|---|---|
| `recheck` stills (runcheck) / statuscheck | PASS / PASS | PASS / PASS |
| `recheck` homecut x1.3 | **FAIL - D418 Twin icons**: 'Mario K', 'Pokem' (56 of 146 px) - unchanged from ca32d9a | **PASS** (Hero, Twin, Green core GAMES + MENU) |
| **D441** Pocket camera pages (`pages` x1.0 / x1.3) | PASS / PASS | **PASS / PASS** - no crash, crash buffer empty |
| D421 ORDER key x1.3 | - | **"ORDER / SET", each word whole** (`frames/s2rpc4_pagesx13_CAMERA_trophies.jpg`); 'Synthetic fixt' and the blank cover unchanged (known) |
| D436 Hero x1.3 | PASS (homecut) | PASS (homecut) |
| D408 / D422 Green core GAMES / MENU x1.3 | PASS (homecut, statuscheck) | PASS |

- **Why D418 still failed:** the Twin icons tray lays its tiles out at ~56-65 dp and draws the whole tray scaled to fit (`TwinScreens`).
  - The size test behind 800's small plate and 801's "More room" (< 56 dp) therefore never fired on the device.
  - The cloud render sized the tile directly. Fixed in **802** (`hw-20261201-8393a55/`).
