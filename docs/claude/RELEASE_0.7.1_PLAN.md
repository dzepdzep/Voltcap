# Voltcap 0.7.1 - final release plan (prepared 1 Dec 2026; NOTHING merged or published - owner approval required)

**Candidate:** QA build **806** = the accepted 804 (`5b5f4e2`) + **Status Bar 2.0 as the only status bar** (owner correction 1 Dec: it
replaces the original bar - `docs/claude/STATUS_BAR_2_REPLACEMENT_806.md`) + version 0.7.1 / 82. 806 needs its own CI build, pin and the
targeted hardware re-run (R0) before the rest; 804 stays pinned as the rollback build.
**806 QA build (release-candidate code):** `voltcap-qa-8e8b677.apk`, SHA-256 `dc147014f8214d242933b9349f544799aafbd1840dba5f2a46ac02a2e3dd11ee`, 0.7.1-qa (82), commit 8e8b677 (all CI green), pinned `claude/qa-apk-pins` / `release-qa-8e8b677/`, ledger `qa-806-8e8b677`; packet **`docs/claude/hw_handoffs/20261201-8e8b677.md`** (R0 re-run + owner checks). Rollback: 804 / `release-qa-5b5f4e2/`.
**808 QA build (fixes for the 806 re-run's findings D445-D450 - the new candidate):** SUMMARY 808.
**808 QA build:** `voltcap-qa-8baf13a.apk`, SHA-256 `d81bd3b52f39001d6d4d3669c7c2e34129b5599d1a04729afc1df61c01b44e6c`, 0.7.1-qa (82), commit 8baf13a (all CI green), pinned `claude/qa-apk-pins` / `release-qa-8baf13a/`, ledger `qa-808-8baf13a`; packet **`docs/claude/hw_handoffs/20261202-8baf13a.md`** (R0b re-run + owner checks). 806 (`release-qa-8e8b677/`) and 804 (`release-qa-5b5f4e2/`) stay pinned for rollback.
**Scope:** PR #24 (layout polish and fixes since 0.7.0) + PR #26 (**Status Bar 2.0 replaces the original status bar**; settings migrated,
the preview switch and the old band removed). **Not in it:** PR #25 AutoTDP (stays separate, HW-40 not approved), Smart Artwork,
pixel font, GB / GBA geometry, new integrations (Switch runtimes, PXPlay), D444 label pass.

## 1. What is still genuinely open before the release (nothing else is - see 2)
| # | Check | Why it is release-critical | How (time) | Who |
|---|---|---|---|---|
| R0b | **808 QA build: short re-run of the 806 findings** (R0 ran 2 Dec - `docs/qa-evidence/hw-20261201-8e8b677/`: prefs806, Fill, stills PASS; FAIL D445-D450, all fixed in 808) | the fixes touch the status bar's tap targets (every layout), no-art tile plates, Green core's header, Night / Storage windows and the QA grader | packet `docs/claude/hw_handoffs/20261202-8baf13a.md`: KONKR `core extra all1 all2 long271` (~75 min), RP Classic `core extra pop13` (~1 h 45 min), unattended | local session (PC) |
| R0 | **806 QA build: CI, pin, targeted re-run of the status bar replacement** (DONE 2 Dec, findings -> R0b) | the status bar now changes on every layout for every user; the 2.0 path was graded on hardware as a preview (KONKR all 53, RP Classic core / extra), but the build without the switch, the migration, Channel's floating bar and the popup gate with 2.0 have not run | packet `docs/claude/hw_handoffs/20261201-8e8b677.md`: KONKR `core extra all1 all2 fill long271`, RP Classic `core extra fill pop13` (unattended; RP Classic pop13 ~60-70 min) | local session (PC) |
| R1 | **Owner checks 1-5** on the 806 build (`docs/qa-evidence/hw-20261201-ca32d9a/OWNER_CHECKS.md`; the HW-41 prep no longer sets a preview): D252 first D-pad press after a touch; HW-41 status bar reveal / hotkey / Settings card by controller; HW-32 alignment setting; D67 big logo; one Fill video; **plus a look at the status bar on your own usual layouts** (it changes for every user) | need a physical controller or a person's eye; the candidate's acceptance is "subject to" them | ~12 min, KONKR + RP Classic, QA app, prep lines in the file | owner |
| R2 | **A6 / D271 very long names in the window scenes** (in R0's KONKR command) | rule 11 (no cut text) was verified with the long-name fixture only on the Odin (17 scenes, 0.6.68); the 13 KONKR scenes it named were never re-checked and the windows have been reworked since | `sh tools/qa/tools/sb2run.sh BW0306N230000845 s1konkr9 long271` - unattended, 2 batches, ~15 min, graded by popclip | local session (PC) |
| R3 | **Thor (`3140972f`): cold start + top screen** | the checklist's device table: crash-on-start history, two screens; this round changed the Twin layouts and the home status bar; no 79x-80x build ran on the Thor (HW-26 Volt second-screen text: optional in the same session - its fix was already in 0.7.0 and the second-screen code is unchanged) | QA app only (LEVEL 1): guarded install of the 804 APK, `sh tools/qa/tools/sb2run.sh 3140972f s3thor "core cold"` (~25 min unattended); optional HW-26 owner look at the lower screen (~3 min). **If the Thor is not available** (not with the owner since 17 Nov per the queue): an explicit owner decision to release without it, with the risk stated - second-screen, start-up and manifest code are unchanged since 0.7.0 - never a silent waiver | local session + owner |
| R4 | **Release build on the owner's PC** (section 4): R8 with the Discord SDK, release signer, secret scan with the real values, RC freeze | the cloud cannot build a release (no release key, no Discord SDK - the build refuses by design); the QA build ran R8 with the same keep rules but not the Discord classes / production manifest | ~20 min | owner (PC) |
| R5 | **Install over 0.7.0 on one handheld + smoke test** (LEVEL 3 - production; owner's explicit approval of that step) | proves the release key / update path and that existing data stays; PRE_RELEASE §1 smoke list | ~10 min | owner |
| R6 | **A7 on the release commit**: full unit suite + static + QA self-tests | rule | cloud: done on this commit (section 3); CI on push | cloud / CI |

Recommended, not blocking (owner decides): **Odin 2 Portal** `core` (`... b92036fb s4odin core`, unattended ~12 min) - a third screen
shape (16:9 1080p) for the text-fitting changes; KONKR (3:2-ish) and RP Classic (4:3) are verified.

## 2. Reconciled - verified, outdated or deferred (no further checks)
**Verified (hardware, QA app, LEVEL 1; evidence folders `docs/qa-evidence/hw-20261201-*`):**
- A2 HW-30 Pocket camera / Pocket classic pages: PASS x1.0 + x1.3 on both devices (801 `pages`; D421 ORDER key, D441 crash, D400 key).
- A2 HW-31 Fill the row: 6 / 6 PASS on both (all re-runs); owner watched 5 / 6 videos (the 6th is R1 #5).
- A2 HW-33 / HW-35 stills, A4 D342 home texts at x1.3: homecut PASS - core / core2 / all1 / all2 on ca32d9a apart from the items
  fixed since (D436 Hero, D418 Twin, D408 Green core), which `recheck` PASSES on 803 and 804 (both devices).
- A3 HW-41 (preview era): 2.0 stills graded on all 53 layouts (KONKR) and core / extra (RP Classic); the 'preview OFF = today's bar' check is
  moot now that the old bar is gone (806) - the 806 re-run (R0) replaces it.
- Popup gate HW-18: 53 / 53 at x1.3 and x1.0 on the RP Classic; badges PASS (D434 closed on 803 / 804).
- G1-G4 gallery findings (Rental shop, Cardboard box, Game shelf, Disc station "Disc View" / CD-ROM / DVD-ROM): owner PASS on device.
- D439 cold start: not an app regression (compile state); KONKR 400-430 ms.
**Outdated checklist entries (superseded by the above):** the A2-A4 cell texts listing older FAILs (D408, D409, D412-D422, D436,
D437, D441) - all fixed and verified on hardware; A8 "not started" (prepared here); A9 HW-40 (applies only if PR #25 ships - it does not).
**Deferred to the next release (documented, not blockers):**
- Performance track (hardware traces first): D24, D61, D109, D12 / D13, D165 / D172. D64: fixed in code (weak-device idle clip pause), the
  RP Classic sample stays INCONCLUSIVE (no clip in the fixture) - behaviour change is owner-approved and listed in the notes.
- D207 Twin window first touch (KONKR touch trace), D332 Flip 2 x1.3 popup gate (45 / 53, known since before this round), HW-13..16
  rule-11 extra windows, HW-19 Thor Android Home after a top-screen launch (LEVEL 2 on the production app - the QA app blocks launches;
  second-screen code unchanged since 0.7.0), Save Sync two-device test, D444 sliding labels (`D444_TRIAGE_PROPOSAL.md`).
- Owner decisions, not defects: D322 pickup timing, D410 Library caption, D411 Night watermark, D432 uniform key row.
- Unreproducible / third-party: D60, D96, D91, D134, D168, D169, D319, D330, D358.
- Not in 0.7.1 by scope: PR #25 AutoTDP (D113-D124; HW-38 / 39 / 40), GB family (D185, D191, D196, D218), Smart Artwork, pixel font,
  Switch runtimes, PXPlay.

**Not re-tested because nothing changed there (git diff v0.7.0..804):** second-screen code, start-up / MainActivity, manifest, sync,
launching, scanning, device / tuner code. New settings (alignment, Status Bar 2.0, D64) live in `voltcap_features`, which backup treats
as portable (GLOBAL) - backed up and restored with no change; their defaults keep today's look.

## 3. Cloud checks on the release commit (A7)
Version 0.7.1 / 82 (`Batch512Test` rule 0.7.x = 81 + patch), UpdateVariantTest, DataIntegrity682bdTest, StatusBar2Preview790Test PASS;
full unit suite 5 316 / 0 failures (806 code, cloud), strict static checks, QA self-tests and guard tests PASS (`SUMMARY.md` 806). CI on the pushed commit.

## 4. Merge sequence (owner approval first - nothing is merged now)
The branches are linear: `main` (v0.7.0) is in PR #24's branch, PR #24's branch is in PR #26's branch; GitHub reports both PRs
mergeable / clean. Use **merge commits** (not squash / rebase): the pinned QA builds and `tools/qa/builds.json` name exact commits
(5b5f4e2, ...), which squashing would drop from main's history.
1. PR #26 (`claude/statusbar-2`) -> PR #24 (`claude/beautiful-edison-au83l0`): mark ready for review, merge (merge commit).
2. Confirm CI green on PR #24's new head.
3. PR #24 -> `main`: mark ready, merge (merge commit). Confirm CI green on main.
4. PR #25 (AutoTDP) stays open and unmerged; after the release it needs main merged into it (no rebase / force push) before any review.
With `gh` (REST only), after approval:
```bash
gh api -X POST repos/dzepdzep/Voltcap/pulls/26/ccr/ready_for_review
```
```bash
gh api -X PUT repos/dzepdzep/Voltcap/pulls/26/merge -f merge_method=merge
```
```bash
gh api -X POST repos/dzepdzep/Voltcap/pulls/24/ccr/ready_for_review
```
```bash
gh api -X PUT repos/dzepdzep/Voltcap/pulls/24/merge -f merge_method=merge
```

## 5. Release build on the owner's PC (after the merges; Windows, project root, Git Bash unless noted)
Keys stay on the PC: `keystore.properties` + `voltcap-release.jks` (gitignored), `screenscraper.properties` / `igdb.properties`.
1. `git fetch origin main && git checkout main && git pull --ff-only` - check `app/build.gradle.kts`: `versionName = "0.7.1"`, `versionCode = 82`.
2. Build from the git checkout itself. `src_copy/` and `project_copy/` are gitignored and not in the repository: if older copies still
   exist on the PC, **do not robocopy them** - they predate the cloud workflow and would put old sources / version back.
3. Build (PowerShell or cmd, release + compat as `release.ps1` does - **not** `release.ps1` itself, it publishes):
   ```bash
   ./gradlew.bat clean assembleRelease assembleCompat
   ```
   Must finish without errors with R8 + resource shrinking on. Keep `app/build/outputs/mapping/release/mapping.txt`.
4. Identity (no SDK needed):
   ```bash
   python tools/release/apkinfo.py app/build/outputs/apk/release/*.apk app/build/outputs/apk/compat/*.apk
   ```
   Expect `com.shelf.launcher`, 82, 0.7.1, and the **same signer as the published v0.7.0 APK** (the release key; `apkinfo.py` /
   `apk_secret_scan.py` name it 88ce4b67...). Compare with v0.7.0's APK from its GitHub release if unsure. Anything else: stop.
5. Secret scan with the real values (prints only names):
   ```bash
   python tools/release/apk_secret_scan.py app/build/outputs/apk/release/*.apk app/build/outputs/apk/compat/*.apk
   ```
   Exit 0 and "none found" required.
6. Freeze the candidate (never publish a rebuild):
   ```bash
   python tools/release/freeze_rc.py 0.7.1 rc1
   ```
   ```bash
   python tools/release/freeze_rc.py --verify
   ```
7. R5 (owner-approved production step): install `release_candidates/0.7.1/Voltcap-0.7.1-rc1-release-*.apk` over 0.7.0 on one handheld
   (`adb install -r`). It must update in place (same key) - never uninstall. Smoke test: start, home, a game launch, Settings,
   Sync status, scraping, RetroAchievements, Discord presence; your data, layouts and profiles unchanged; the status bar is the 2.0 one
   with your Follow / Always / Minimal choice kept.

## 6. Publish (only after the owner's explicit "release" - not now)
From the frozen files, with the final notes (`docs/claude/RELEASE_0.7.1_NOTES.md`, the "Release notes" section):
- tag `v0.7.1` on main's merge commit; GitHub release "Voltcap 0.7.1";
- assets in this order (as `release.ps1`): `Voltcap-0.7.1-compat.apk` first, then `Voltcap-0.7.1.apk`, then the `.dm` profiles - renamed
  copies of the frozen RC files, hashes checked against `release_candidates/SHA256SUMS.txt`;
- archive `mapping.txt` with the release; keep `v0.7.0` and `main` protected (no force pushes, no tag moves).
