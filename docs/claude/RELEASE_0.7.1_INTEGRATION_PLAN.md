# Voltcap 0.7.1 - consolidated integration plan (3 Dec 2026; owner request; NOTHING merged or published - owner approval for every merge)

One substantial 0.7.1: Status Bar 2.0 + stabilization, Smart Artwork (Automatic default), native runtimes (Peanuts / Banana Native,
NUP / Nutshell, compatibility notes), Joey64, and AutoTDP **only if its hardware safety gate passes**. PXPlay stays separate (not in 0.7.1).
Version stays `0.7.1` / 82. Gate list for the release itself: `RELEASE_0.7.1_RC_CHECKLIST.md` (this plan adds rows I1-I6 there).

## Branches (checked 3 Dec against `claude/statusbar-2` 07d85c08, CI verify 47162512413 green)
| Branch | Content | vs statusbar-2 | Trial merge (cloud, scratch, not pushed) |
|---|---|---|---|
| `claude/statusbar-2` (PR #26, contains PR #24) | SB2 as the only bar, 808-816b stabilization | base | - |
| `claude/smart-art-fallback` (43cd004f) | Smart Artwork 776-816; already carries the release line | +26 / -1 | code clean; conflicts only SUMMARY.md, VOLTCAP_COMPLETION_CHECKLIST.md, defects.json (1 hunk each) |
| `claude/native-runtimes` (133bf1fc) | Peanuts / Banana Native, .nup / .nutshell scan + dedupe + launch, readiness notes, QA planned-launch log, Joey64 | +6 / -122 (based on main) | code clean (8 data / ui files, no overlap with SB2); conflict only HARDWARE_QA_QUEUE.md |
| `claude/autotdp-audit` (PR #25, 084ccc35; **the local session is rebasing it onto 07d85c08 as `claude/autotdp-071`** - that branch replaces it here; cloud does not touch either) | AutoTDP / Heat Guard / tuner fail-safes | +9 / -122 (based on main) | code clean (device/tune + R1Extras, QuickSettings, PerfOverlayService, OverlayControlActivity); conflicts only SUMMARY.md, HW queue |
**Combined test run (cloud, 3 Dec, scratch merge of all four, doc conflicts taken from statusbar-2): full unit suite 5572 tests, 0 failures; static checks `--strict` PASS.** Compiled and unit-tested only - no APK, no hardware. Before the default change and without the local `autotdp-071` rebase.

## Order (one integration branch `claude/release-0.7.1` from statusbar-2; PR into main; the source PRs stay as they are)
1. **statusbar-2** as the base (verified on hardware; D494 / D503 816b re-check pending - RC checklist G3).
2. **smart-art-fallback** merge. Then the one code change: `Features.missingArt` default `AS_DESIGNED -> AUTOMATIC`.
   Preserves explicit choices by construction: `EnumPref` reads the stored name and only falls back to the default when the key is absent
   (nobody who picked a value is changed; 0.7.0 users never had the key -> Automatic). Backed up with the whole `voltcap_features` file.
   Test: a stored `AS_DESIGNED` / `CROP` stays; an absent key reads `AUTOMATIC`; the SmartArt tests that assume the old default are updated, not weakened.
3. **native-runtimes** merge (incl. Joey64). Additive: own catalog rows, own extensions, launch only through existing GameLauncher paths.
4. **autotdp-071** (local session's rebase: real RP Classic / KONKR TuneSim tables, Mali GPU tuning unsupported, D504) merge **last and only after** HW-36, HW-38, HW-39 PASS and HW-40 PASS (HW-40 needs the owner's separate GO).
   State 3 Dec (local session): KONKR has no PServerBinder (the tuner can write no clock there); RP Classic has it; **HW-40 ABORTED** (no independently verified recovery path outside the QA app) - so today AutoTDP does NOT meet the gate (audit blocker 1: device evidence or an accepted documented mitigation).
   If any is not PASS by the release date: 0.7.1 ships without it (step 4 skipped, nothing else changes) and AutoTDP goes to 0.7.2.
Doc conflicts: union (both sides' SUMMARY entries newest first; HW queue keeps every HW entry; defects.json per-id, the newer status wins).

## Regression required on the integrated branch (once, not repeated per branch)
- Cloud: full unit suite (2 Linux images, CI verify), static checks `--strict`, `test_qa.py`, one `[qa-apk]` build -> pin -> packet.
- Hardware (local session, LEVEL 1, QA app), only what integration changes:
  - I1 Smart Artwork Automatic as the default: one walk of Tiles / Hero tiles / Hub on the RP Classic x1.3 + the KONKR band (the two HW-34 rows still NOT TESTED). No flicker, focus = art.
  - I2 Upgrade keeps choices: install the integrated QA APK over the 816b QA app with a stored "As designed" -> still As designed (prefs806 pattern).
  - I3 Native runtimes: HW-42 (Joey64) + the Peanuts packet - scan, one entry per game, planned-launch log; owner-present `am start` replay (needs Peanuts / Joey64 installed).
  - I4 G3: D494 / D503 shots (already queued for 816b; reuse if the integrated build has no UI change since).
  - I5 AutoTDP: HW-36 / 38 / 39 by the local session; HW-40 only after the owner's explicit GO. Evidence on the AutoTDP build, then a short smoke on the integrated build (R1 Power, tiles, notification) - not a full re-run.
  - I6 G5 physical controller (owner, ~10 min) - once, on the integrated build.
- Not repeated: SB2 53-layout walks, popup gate, prefs806, HW-34 rows that passed, 808-815c evidence.

## Coordination
- Local session: HW-36 / 38 / 39 now; HW-40 after the owner's GO; I1-I4 on the integrated QA build; pins via `claude/qa-apk-pins`.
- Cloud session: builds the integration branch, resolves doc conflicts, the default change + its test, CI, pin, packet. No hardware.
- Owner approvals needed: (a) create / push `claude/release-0.7.1` with merges 1-3, (b) HW-40 GO, (c) merge 4 if the gate passes, (d) PR into main, release build, install over 0.7.0, publish.
- **Cloud -> local reply (3 Dec, cross-session messages are blocked):** no cloud work in flight on PR #25 / `claude/autotdp-audit` /
  `claude/autotdp-071`; the cloud only did a scratch trial merge (not pushed) and will not touch those branches.
