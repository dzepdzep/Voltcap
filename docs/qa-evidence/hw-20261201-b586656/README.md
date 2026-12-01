# Hardware QA 1 Dec 2026: `recheck` on the 803 build (b586656) - the verified build

**Label: QA** (isolated QA app `com.shelf.launcher.qa`, LEVEL 1). Not production evidence.
- **Build:** ledger `qa-803-b586656`, APK SHA-256 `f45ca69b...` (CI run 46704523168; source-check 46704523095: 6 032 tests ended, 0 failed).
  Pinned on `claude/qa-apk-pins` / `release-qa-b586656/`. Guarded install on both devices.
- **Devices (USB, guard PASS):** KONKR `BW0306N230000845` and RP Classic `MC94516AQF091001112`. Production vc81 was unchanged on both and never touched.
  The QA app was left in front and its settings restored.

| Item | KONKR (s1konkr6) | RP Classic (s2rpc6) |
|---|---|---|
| `recheck` stills / statuscheck / homecut x1.3 | **PASS / PASS / PASS** | **PASS / PASS / PASS** |
| D418 Twin icons tile names | **PASS** (fixed in 802) | PASS |
| D436 Hero side list | PASS | PASS |
| D408 Green core GAMES (header, panel) | PASS | PASS |
| D408 header on a longer category (802's failure) | - | **PASS** - extra capture `gchdr/`: Game Boy category at x1.3, header 'GAME BOY' 172 of 172 px, homecut PASS (`gchdr.sh`, QA hooks only) |
| D422 Green core MENU | PASS | PASS |

- **D441 / D421** (the camera pages) were verified on 801 (`hw-20261201-5dd805b/`): `pages` PASS x1.0 / x1.3 on both, no crash, ORDER key whole.
  802 and 803 do not touch those pages.
- **pop10, all 53 layouts x1.0 (s2rpc7, the owner's "do 2"):** popclip PASS on batches 1, 2, 4, 5, 6 and 9 / 10 in batch 3. Badges PASS
  on b1, b2, b4, b5; **D434 Consoles no longer flagged**; b6 NOT TESTED (no tile with two badges).
  - **FAIL - Twin icons / Twin desk:** the focused no-art tile's progress chip ('40%') over the name that 802's roomy plate spreads over the whole
    tile (badgecheck "PROGRESS covers text", popclip home overlap). Frames: `frames/s2rpc7_pop10b3_*`.
  - Fixed and verified in **804** (`hw-20261201-5b5f4e2/`).
- **Not run:** the owner-only checks (`hw-20261201-ca32d9a/OWNER_CHECKS.md`).
