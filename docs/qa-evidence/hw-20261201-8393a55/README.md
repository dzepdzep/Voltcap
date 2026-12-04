# Hardware QA 1 Dec 2026: `recheck` on the 802 build (8393a55)

**Label: QA** (isolated QA app, LEVEL 1). Build: ledger `qa-802-8393a55`, APK SHA-256 `4868776c...` (CI run 46698320792; guarded install on both devices).
Production vc81 was unchanged on both.

| Item | KONKR (s1konkr5) | RP Classic (s2rpc5) |
|---|---|---|
| stills / statuscheck | PASS / PASS | PASS / PASS |
| homecut x1.3 | **PASS - D418 fixed on the device**: Twin icons names whole, no console badge on no-art tiles (owner's "More room") | **FAIL - D408**: Green core GAMES header 'GAME BOY' slid, 86 of 172 px |

- **The RP Classic failure:** this run's Green core was on the Game Boy category, left over from the pages walk.
  - The header's path shared the free room 50 / 50 with the spacer before the L2 / R2 / SORT / SEARCH keys. 'ALL' fitted in its half; 'GAME BOY' did not.
  - The 801 run had passed only because its category was 'ALL'. Fixed in **803** (`hw-20261201-b586656/`).
