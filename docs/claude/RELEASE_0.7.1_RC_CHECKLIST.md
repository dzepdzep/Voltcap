# Voltcap 0.7.1 - final release-candidate checklist (3 Dec 2026; NOTHING merged, tagged or published - owner approval for every step)

Supersedes the open-items table in `RELEASE_0.7.1_PLAN.md` section 1 (its build / merge / publish steps, sections 4-6, still apply).

## The candidate
| | |
|---|---|
| Code | `claude/statusbar-2` (PR #26, draft, on top of PR #24) at the 816b stabilization: app code of `07d85c08` (815c + D494 Pocket tabs + D503 Hero tiles title) |
| QA build | 816b: the `[qa-apk]` run of `07d85c08` (47162512491), to be pinned; previous `qa-815c-fb5b600` (`release-qa-fb5b600/`, APK `f5bce953...`) stays as rollback with `release-qa-6650000/` and `release-qa-fb4376f/` |
| Version | `0.7.1` / versionCode 82 (`app/build.gradle.kts`) |
| Scope | **Changed 3 Dec (owner): one consolidated 0.7.1** - PR #24 + PR #26 + Smart Artwork (Automatic default) + native runtimes + Joey64, AutoTDP only if its safety gate passes; see `RELEASE_0.7.1_INTEGRATION_PLAN.md` (rows I1-I6). **Not in:** PXPlay, pixel font, GB geometry |
| Notes | `docs/claude/RELEASE_0.7.1_NOTES.md` (updated for 808-815c) |

## Gate (each must be DONE or have an owner decision before the merge)
| # | Item | State (3 Dec) | Evidence / next |
|---|---|---|---|
| G1 | CI verify (full unit suite on 2 Linux images) on the candidate commit | **see the last line of this file** | `07d85c08` run 47162512413 (the runs on `bac9d0ac` / `6bcb8760` were cancelled by the next pushes); `6650000e` (all fixes but D501) green |
| G2 | Stabilization defects D445-D501 | **DONE on hardware** apart from the rows below - reconciled in `tools/qa/defects.json` (`recon_816`) | 808-815c evidence: `docs/qa-evidence/hw-20261202-*`, `hw-20261203-529913e`, `hw-20261203-815b` |
| G3 | D494 Pocket tab at x1.3 crowded + D503 Hero tiles title | **FIXED IN CODE (816b), hardware NOT TESTED** | local session: Pocket x1.3 crowded `clashcheck` + a Hero tiles shot of QA Case PS3 on the RP Classic with the 816b QA APK |
| G4 | Owner glances (look, not grading) | **OWNER** | D498 short name 'Genesis' at x1.3 (`hw-20261203-815b/frames/d498_rpc_pq_x10_x13.jpg`); D480 crowded bar drops points before % (approved behaviour - confirm the look); D481 Pocket footer, D484 Dashboard Now playing x1.3 (frames in the 815b run) |
| G5 | Physical controller (R1) | **OWNER** | D252 first press after touch; Settings: search pick (D485), ▼ from 'Hidden' (D486), ▶ at a chip row's end (D455); status bar reveal hotkey (HW-41) - all PASS with INJECTED keys only |
| G6 | Thor (R3: cold start + top screen) | **OWNER DECISION** | the Thor has not been with the owner since 17 Nov; second-screen / start-up / manifest code unchanged since 0.7.0 - release without it only by an explicit owner decision |
| G7 | D483 TV room art | **DECIDED (owner, 3 Dec): keep the TV room as it was** - no replacement art | none |
| G8 | Open, not release-blocking | documented | D444 slide-at-rest triage, D492 grader false positives, D493 Windows py launcher (workaround), D497 (Smart Artwork only) |
| G9 | Release build on the owner's PC (R4) | after the merges | PLAN section 5: R8 + Discord SDK, release signer = v0.7.0's (88ce4b67...), secret scan with real values, `freeze_rc.py 0.7.1 rc1` |
| G10 | Install over 0.7.0 + smoke test (R5, LEVEL 3) | owner's explicit approval of that step | PLAN section 5 step 7 |
| G11 | Merge PR #26 -> PR #24 -> main (merge commits), then publish | owner's explicit approval | PLAN sections 4 and 6 |

## Not repeated (passed, unchanged since)
prefs806 migration, Fill 6 / 6, HW-30 pages, popup gate 53 / 53, D439 cold start, G1-G4 gallery items, long271 (D448), the 806 R0 checks,
814 Classic alignment, 815b Hub / Bar / Hero tiles alignment, 815c D501.

## CI on the candidate
**GREEN** - run 47162512413 on `07d85c08` (both Linux images, full unit suite), 3 Dec; the `[qa-apk]` run 47162512491 succeeded (QA build to pin).

## Fastest path to the release (owner)
1. Local session: pin the 816b QA build, re-run G3 (two shots on the RP Classic). Owner: decide G6 (release without the Thor). G7 is decided.
2. Glance G4 and press the G5 keys once on a pad (about 10 minutes).
3. Approve the merges (G11), build the release on the PC (G9), approve the install over 0.7.0 (G10), then publish.

**Consolidated candidate (`claude/release-0.7.1`): GREEN** - verify run 47187934163 on `016e7337` (attempt 2; attempt 1 hit the D510 intermittent HomeCut test on one image), QA build `qa-817-e5caa69` (APK `961eabe8...`, pinned `release-qa-e5caa69/`, app code identical to 016e7337).

## FINAL PATH (owner, 3 Dec late: release 0.7.1 now incl. the validated AutoTDP, fan behaviour unchanged)
Release line: **`claude/release-0.7.1-autotdp`** = `claude/release-0.7.1` (1ae00664: stabilization + Smart Artwork + native runtimes /
Joey64 + lights + KONKR note + D511 + D512) + `claude/autotdp-071` (never `claude/autotdp-hwtest`) + the 779 fan changes switched OFF
(`TuneFailSafe.FAN_CHANGES_ENABLED = false`, FanUnchanged071Test). Deferred: D444 D492 D493 D510 D513 D514, HW-36 (real fan), PXPlay.
1. Cloud: **DONE** - CI green on `6ac96e6d` (verify 47216955892, QA 47216955894); pin `release-qa-6ac96e6/` APK `60a1a888...`; ledger `qa-817e-6ac96e6`.
2. Local (LEVEL 1, QA app, that pin): I1 I2 I3 I4 I7 (CURRENT_TASK) + a short AutoTDP smoke (R1 Power tile on the RP Classic root test
   build only if the QA app cannot show it). Owner: G5 controller (~10 min).
3. Owner approval -> one PR `claude/release-0.7.1-autotdp` -> `main`, merge commit (PRs #24 / #25 / #26 are contained; close them as merged-through).
4. PC (keys stay there): PLAN section 5 steps 1-6 on main (assembleRelease + assembleCompat, apkinfo signer = v0.7.0's 88ce4b67..., secret
   scan, `freeze_rc.py 0.7.1 rc1`).
5. Upgrade check, LEVEL 3, owner-approved: `adb install -r` the frozen release APK over 0.7.0 on one handheld (never uninstall);
   before: note layouts / profiles / categories / a stored "Missing wide artwork" choice / lights colour; after: all the same, the app starts,
   a game launches, Settings opens. Rollback = reinstall v0.7.0's APK over it (same key, `-r -d`), data kept.
6. Owner's explicit "publish" -> tag `v0.7.1` on main's merge commit, GitHub release "Voltcap 0.7.1" with the GitHub text from
   `RELEASE_0.7.1_NOTES.md`; assets: `Voltcap-0.7.1-compat.apk`, `Voltcap-0.7.1.apk`, the `.dm` profiles (frozen RC copies, hashes vs
   `release_candidates/SHA256SUMS.txt`); archive `mapping.txt`.
