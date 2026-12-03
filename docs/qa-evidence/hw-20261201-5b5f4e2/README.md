# Hardware QA 1 Dec 2026: the 804 build (5b5f4e2) - the final verified build

**Label: QA** (isolated QA app `com.shelf.launcher.qa`, LEVEL 1). Not production evidence.
- **Build:** ledger `qa-804-5b5f4e2`, APK SHA-256 `aaec37ce...` (CI run 46724174640; source-check 46724174696: 6 032 tests ended, 0 failed).
  Pinned on `claude/qa-apk-pins` / `release-qa-5b5f4e2/`. Guarded install on both devices. Production vc81 was unchanged on both.
- **Why 804:** the owner-requested optional pop10 on 803 (`hw-20261201-b586656/s2rpc7/`) found the Twin icons / Twin desk focused tile's progress chip
  ('40%') over the name that 802's roomy plate spreads over the whole tile. A roomy tile now keeps no corner chips.

| Run | Result |
|---|---|
| RP Classic `popsome.sh` (sb2run's popgate for chosen layouts): CONSOLES, TWIN_DESK, TWIN_ICONS, TWIN_SHOWCASE - x1.0 and x1.3 (s2rpc8) | **popclip 4 / 4 PASS at both scales; badgecheck PASS 26 / 26 (x1.0), 10 / 10 (x1.3)** - D434 Consoles and the Twin chip fixed |
| KONKR `recheck` (s1konkr8): Hero, Twin icons, Green core GAMES + MENU | **stills, statuscheck, homecut all PASS** |
| Production app unchanged | PASS on both |

The 803 pop10 run (all 53 layouts, x1.0) is in `hw-20261201-b586656/s2rpc7/`.
- Batches 1, 2, 4, 5 and 6: popclip PASS.
- Batch 3: 9 / 10 popclip and the Twin badges FAILED. That is the chip, fixed here.
- Batch 6 badges: NOT TESTED as before (no tile with two badges).
