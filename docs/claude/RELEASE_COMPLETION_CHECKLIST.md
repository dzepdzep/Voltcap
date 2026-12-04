# VoltCap - completion checklist to a stable release (target: before 14 Dec 2026, only if quality allows)

Owner, 30 Nov 2026: "final development and stabilization phase ... finish the launcher, not keep expanding its scope ... completing and
polishing existing functionality over new features ... Do not compromise safety, performance or quality to meet that date."

**Whole project (every requested feature, also those deferred past 0.7.1 - native runtimes, PXPlay, AutoTDP, fallback artwork):
`docs/claude/VOLTCAP_COMPLETION_CHECKLIST.md` (owner 2 Dec 2026).** This file stays the release's list.

This is the single list that decides "finished". Sources:
- `tools/qa/defects.json`: 402 entries, 85 not closed (open / suspect / fixed but not hardware-verified);
- `docs/claude/HARDWARE_QA_QUEUE.md`;
- `docs/ROADMAP_POST_070.md`;
- `tools/release/PRE_RELEASE_CHECKLIST.md`;
- the open PRs.

Status words:
- IMPL: code exists.
- AUTO: automated tests / CI / cloud render.
- HW: verified on a handheld (QA app).
- OWNER: approved by the owner.

Keep this file current. DEV_HANDOVER.md links here.

## Proposed scope of the release (v0.7.1) - decision for the owner
| Track | In the release? | Why |
|---|---|---|
| PR #24 visual stabilisation (770a-779) | **Yes**, after HW-30..35 PASS + owner look | Polish and fixes of existing layouts. Green CI. |
| PR #26 Status Bar 2.0 | **Yes - it REPLACES the original status bar** (owner correction 1 Dec, 806) | One status bar for all 53 layouts; preview switch and old band removed; settings migrated (`STATUS_BAR_2_REPLACEMENT_806.md`). Needs the 806 build's re-run (R0). |
| PR #25 AutoTDP / one performance scope | **No** - unless HW-40 is resolved | HW-40 (real-clock recovery after process death) is release-blocking and needs the owner's separate GO for real-clock testing. Tuner frozen. |
| Smart Artwork (`claude/smart-art-fallback`) | Owner decision | As designed stays default; the branch needs a rebase on PR #24 + HW-34. |
| D403 pixel font, play-anchor rule, pixel font 62.5 %, badges, GBA / GB geometry prototype | **No** (future) | Experiments / not approved; each reflows many layouts. |
| Switch runtimes, PXPlay | **No** (future) | New integrations - out of the stabilisation scope. |

## A. Release blockers - RECONCILED 1 Dec 2026 (805, updated 806) against the latest evidence; candidate = QA build 806 (804 + Status Bar 2.0 as the only status bar)
Older cell texts (the FAIL history of 795-803) are in git history and `SUMMARY.md`; every FAIL they listed is fixed and verified below.
Plan, merge steps and PC build steps: **`docs/claude/RELEASE_0.7.1_PLAN.md`**. Release notes: `docs/claude/RELEASE_0.7.1_NOTES.md`.
| # | Item | State (evidence) | Still needed |
|---|---|---|---|
| A1 | Owner GO: scope + merge order PR #26 -> PR #24 -> main | candidate accepted (804); merge sequence prepared (plan §4); both PRs mergeable / clean | **owner: release approval + merges** |
| A2 | HW-30, 31, 32, 33, 35 (PR #24 on KONKR + RP Classic, x1.0 / x1.3) | **HW**: HW-30 pages PASS both (801); HW-31 6 / 6 both, 5 / 6 videos watched; HW-33 / 35 homecut PASS (ca32d9a core / all, 803-804 recheck) | **owner: HW-32 alignment + the 6th Fill video (R1)** |
| A3 | HW-41 Status Bar 2.0 - now THE status bar (806) | **R0 2 Dec (docs/qa-evidence/hw-20261201-8e8b677/): prefs806 PASS both, statuscheck only D410 / D411; homecut FAIL D445 (KONKR) / D446 (RP Classic); pop13 51 / 53 (D449, D450 - D450 new with 806).** **808: all four fixed (D445 plate room + grader, D446 header tracking, D449 tilted-text grading, D450 24 dp status targets) - the 808 re-run (R0b) decides.** **R0b 2 Dec (docs/qa-evidence/hw-20261202-8baf13a/README.md): D446 / D449 / D450 PASS on hardware; D445 PASS on the KONKR, a new instance on the RP Classic Bar (unfocused 'WWE SmackDown' 101 of 202 px) - FAIL; statuscheck only D410 / D411 (owner approval, gallery sent). Owner checks reveal / hotkey / Settings card automated: PASS (physical controller plug optional).** 2.0 graded on hardware as a preview (KONKR all 53 layouts, RP Classic core / extra; remaining statuscheck items D410 / D411 are owner-decision suspects); replacement code + migration: cloud tests (StatusBar2Replace806Test, StatusAudit790RoboTest on every build) **809: D450 tap area kept >= 24 dp without growing the bar; D445 owner rule (selected + adjacent title only) + room for cards; D446 console short name; D449 artefact confirmed in the cloud - 809 re-run.** | **R0: the 806 re-run (stills / statuscheck / homecut all 53, Channel with its bar, popup gate x1.3, Fill); owner: reveal / hotkey / Settings card + a look at your usual layouts (R1)** |
| A4 | D342 home texts cut at x1.3 | **DONE - HW**: homecut PASS on both devices (ca32d9a core / core2 / all1 / all2 + 803 / 804 recheck: D412-D418, D422, D436, D437 fixed) | - |
| A5 | D252 first D-pad press after a touch | fixed (477b), KONKR ADB-verified | **owner: 1 min with a physical controller (R1)** |
| A6 | D271 very long game names in the window scenes | **R0 2 Dec, KONKR x1.3 long271: 11 / 13 - FAIL D447 Night (MAKER value off view), D448 Storage (save line no room) - both pre-existing since 0.7.0, fixed in 808 (Night's panel ends at a whole fact row; Storage's plain status line gives way whole, SAVE SYNC one press away); the 808 re-run's `long271` decides.** **R0b 2 Dec: batch 1 7 / 7 PASS (D447 fixed); batch 2 5 / 6 - D448 still FAIL (save line cut by 18 px).** **code DONE** (WinFullText in every listed scene; `Batch478Test` fails any scene that cuts the name at a line limit); verified with the long-name fixture **only on the Odin** (17 scenes, 0.6.68) - the 13 KONKR scenes were never re-run and the windows were reworked since. The popup gate's 53 / 53 used real names. **Outstanding = hardware evidence, not code.** **809: Storage's save line moves under the name plate when the menu leaves no room (808's give-way FAILed on hardware: cut 18 px); Night per-row stacking - 809 re-run.** | **R2: `sb2run.sh BW0306N230000845 s1konkr9 long271` (~15 min, unattended)** |
| A7 | Unit suite + static + QA self-tests on the release commit | **AUTO**: 804 full suite 5 316 / 0 failures (cloud) and 6 032 / 0 (CI); release commit (0.7.1 / 82 + 806): 5 316 / 0 failures, static strict PASS, self-tests 304 OK (SUMMARY 806) | CI on the push; CI on the merged main |
| A8 | Production build: version, signing, R8, secret scan, RC freeze, install over 0.7.0 | **prepared**: version 0.7.1 / 82 committed; steps in plan §5. The QA build already runs R8 + resource shrinking with the same keep rules (hardware-verified); the release variant (Discord SDK, production manifest, release key) can only be built on the PC | **owner PC: R4 + R5** |
| A9 | HW-40 AutoTDP real clocks | **N/A for 0.7.1** - PR #25 is not in the release | - (stays with PR #25) |
| A10 | Device compatibility beyond KONKR + RP Classic | **R0 2 Dec: the Thor was not connected - R3 NOT TESTED.** Thor never ran a 79x-80x build; this round changed the Twin layouts and the home status bar | **R3: Thor `core cold` (~25 min; HW-26 optional - already in 0.7.0, unchanged); if the Thor is unavailable: owner decision with the risk stated**; Odin 2 Portal `core` recommended, not blocking |

## B. Functional issues - classified (none blocks 0.7.1; each deferred with its reason)
| Item | Classification | Reason / next step (next release) |
|---|---|---|
| D24, D61, D109, D12 / D13, D165 / D172 | deferred - performance track | need device traces first; no regression in this round (D439 cold start = compile state; KONKR 400-430 ms) |
| D64 idle clip on weak devices | fixed in code (792, owner-approved default for weak devices); RP Classic sample INCONCLUSIVE (no clip in the fixture) | listed in the release notes; measure with a real clip later |
| D207 Twin window first touch on the KONKR | deferred - hardware-dependent | KONKR touch trace; Odin PASS |
| D332 Flip 2 x1.3 popup gate 45 / 53 | deferred - Flip 2 not in the release device set; known before this round | S4 session after the release |
| D319, D134, D330, D358 | unreproducible / flaky test env (records unchanged) | not reproduced since (56 traced rounds; full suites clean) |
| HW-13..16 rule-11 extra windows, HW-19 / HW-26 Thor dual-screen | HW-26: optional in R3 (fix already in 0.7.0, code unchanged); HW-19: deferred (LEVEL 2 production read-only, the QA app blocks launches; second-screen code unchanged); HW-13..16: deferred | the popup gate 53 / 53 covers the game windows; Save Vault / Settings / prompts next release |
| D60 Thor accessibility service | third-party, documented | - |
| Save Sync two-device end-to-end | deferred - unchanged code since 0.7.0 | owner's two-device script |
| AutoTDP D113-D124 | not in 0.7.1 | ships with PR #25 only |

## C. Visual polish - classified
| Item | Classification |
|---|---|
| Status Bar 2.0 per-layout designs (53) | in 0.7.1 as **the** status bar (806); validation R0 |
| D399 / D400 / D404 / D405 / D406 | covered by the A2 / A4 hardware runs (D400: pages PASS both; D399: Green core header PASS with D408; D404 / D405 / D406: homecut and popup gate 53 / 53 PASS) - no separate sign-off; records stay 'awaiting hardware' until someone ties a run to each |
| D352 Twin icons badge spacing | superseded by 801-804 (small no-art tiles carry no badges / chips); badgecheck PASS 26 / 26 + 10 / 10 on 804 |
| D444 labels that slide at rest (15 layouts) | deferred - `D444_TRIAGE_PROPOSAL.md` (one small change after the release) |
| D322 pickup timing, D410, D411, D432 | owner decisions (not defects) |
| D96 / D168 / D169 / D91 art / title suspects | unreproducible in the cloud / asset-specific - kept as suspects |
| D185 / D191 / D196 / D218 GB family | not in 0.7.1 (GB prototype track) |
| D298 Airy fallback title, D407 walk identity | low; deferred (no regression reported on the S1 / S2 runs) |

## D. Optional future improvements (after the release - not started now)
- Switch runtimes, PXPlay per-game entries, Peanuts / Banana Native.
- D403 pixel font descent, pixel font 62.5 %, badge styles, play / category anchor rule.
- GBA / GB physical-model prototype (not approved), Smart Artwork Automatic as default.
- AutoTDP release (after HW-38 / 39 / 40 evidence).
- Favourite layouts / presets quick switch, exportable QA diagnostics (approved recommendations tracker).

## Measurable progress (update every session)
| Measure | 30 Nov 2026 |
|---|---|
| Release blockers done | **805 (1 Dec): A4 done; A9 N/A; A7 done in the cloud (CI on main after the merges); A1 / A2 / A3 / A5 wait on the owner (R1 + approval); A6 needs R2 (long271, ~15 min); A8 needs the PC build (R4 / R5); A10 needs the Thor (R3).** |
| Defects not closed (`defects.json`) | **801: D418 (owner 'More room'), D436 (no break past the condense limit), D441 all-meter hardening on top of 800; D434 fixed in QA tooling.** **Re-run 2 ca32d9a: +3 (D441 high app crash - Pocket camera meter; D442, D443 QA tooling); verified on hardware: D414, D437, D433, D438, D440b; D439 closed (not an app regression); still open: D436, D418, D408 x1.3, D421 (RP Classic, blocked by D441), D422 (not captured).** 85 of 402 at the start of 30 Nov. **Audit 792 (`docs/claude/DEFECT_AUDIT_792.md`):** 39 fixed awaiting hardware, 15 hardware-dependent (D24 moved here: it needs a device cold-start sample), 14 deferred (8 with AutoTDP, 6 GB track / third-party), 6 fixed in QA tooling (D138 added in 792), 0 genuinely open (794: D67 and D352 fixed, D399 partly fixed - its Details-key part is located by S2's popup gate), 7 unreproducible, 1 verified on hardware (D350), 1 not a defect (D297), 1 owner decision (D322). None closed on cloud checks alone. **1 Dec: +27 new (D408-D434: 20 app findings, 7 QA-tooling / safety), D342 reopened. Re-run fdc18e5: +6 (D435-D440: 3 app / perf - D436 Hero, D437 Terminal, D439 RP Classic cold start; 3 QA tooling - D435 fixed locally, D438, D440); fixed on hardware: D409, D412, D413, D415, D416, D417, D419, D420, D424, D426, D427, D430, D431. 798 (cloud): fixed in code, awaiting hardware D414, D418, D421, D422, D436, D437; QA tooling fixed D438, D440a / b (D440c explained), D435 selftest; D439 analysed (A/B pending); D408 made reachable.** |
| Hardware requests open (HW queue) | **Re-run 2 1 Dec ca32d9a: HW-18 x1.3 + x1.0 53 / 53 PASS; HW-31 6/6 both; HW-30 KONKR PASS, RP Classic crash (D441); D439 closed (compile state: 1273-1315 ms after compiling the QA package).** **Re-run 1 Dec fdc18e5: HW-18 x1.3 53 / 53 PASS; HW-31 6/6 both; HW-30 D421 FAIL; cold start RP Classic +45 % (D439).** 21 (HW-41, 35, 33, 32, 31, 30, 28, 26, 25, 24, 22, 21, 19, 18, 16, 15, 14, 13, 9, 8, 7; HW-3 blocked) **1 Dec: HW-31 automated PASS (owner video watch left); HW-30 FAIL on RP Classic; HW-18 RP Classic x1.3 48 / 53, x1.0 51 / 53 PASS (D419, D420, D430, D431, D433, D434); HW-41 touch PASS; HW-41 / 35 / 33 IN PROGRESS; HW-32 NOT TESTED.** |
| PRs open for the release | 2 (#24, #26), both draft, CI green |
| Hardware sessions needed (estimate) | KONKR + RP Classic: 2 x 15 min; Thor: 1 x 15 min; Flip 2: 1 x 15 min. **793: S1 / S2 / S4 are one command each (`sb2run.sh`, ~9-14 min unattended); owner time per device ~5 min screenshots + ~3 min controller (S1)** |
| QA APK installs needed | **1 per device** for the re-run 2 (ca32d9a = a71d094 + the 798 fixes) |

## Is 14 December realistic?
Yes for v0.7.1 = PR #24 + Status Bar 2.0 (off), **if**:
- the hardware sessions for A2 / A3 / A5 happen by about 7 Dec;
- the owner approves the scope (A1).

The cloud items A4 / A6 fit in the cloud days before that. Not realistic for AutoTDP (A9 needs approved real-clock testing) - it
should follow in a later release.

## Hardware validation - grouped into the fewest sessions (Level 1, QA app only, USB, never the Google TV Streamer)
**806 QA build (release-candidate code):** `voltcap-qa-8e8b677.apk`, SHA-256 `dc147014f8214d242933b9349f544799aafbd1840dba5f2a46ac02a2e3dd11ee`, 0.7.1-qa (82), commit 8e8b677 (all CI green), pinned `claude/qa-apk-pins` / `release-qa-8e8b677/`, ledger `qa-806-8e8b677`; packet **`docs/claude/hw_handoffs/20261201-8e8b677.md`** (R0 re-run + owner checks). Rollback: 804 / `release-qa-5b5f4e2/`.

(Previous, the rollback build) **FINAL VERIFIED QA BUILD (804):** `voltcap-qa-5b5f4e2.apk`, SHA-256 `aaec37ce15d6e77851cf42f32d4589914a2f6dae9de235cadcfbc95c300407ea`, commit 5b5f4e2c
(all CI green), pinned on `claude/qa-apk-pins` / `release-qa-5b5f4e2/`, ledger `qa-804-5b5f4e2`; packet `docs/claude/hw_handoffs/20261201-5b5f4e2.md`.
Verified: docs/qa-evidence/hw-20261201-5b5f4e2/README.md (+ 803's `recheck` and pop10, 801's `pages`). Left: the owner's checks (OWNER_CHECKS.md).

(Superseded) **VERIFIED QA BUILD (803):** `voltcap-qa-b586656.apk`, SHA-256 `f45ca69b36045e8f0d137a0c82a9e7fd9707ebc6a36d1ab2f8e36f4e814c7094`, commit b586656e
(all CI green: 6 032 tests ended, 0 failed), pinned on `claude/qa-apk-pins` / `release-qa-b586656/`, ledger `qa-803-b586656`; KONKR + RP Classic
`recheck` all PASS (docs/qa-evidence/hw-20261201-b586656/README.md), `pages` PASS on 801 (docs/qa-evidence/hw-20261201-5dd805b/). Packet `docs/claude/hw_handoffs/20261201-b586656.md`
(what is left: the owner's checks; pop10 for D434 optional).

(Superseded) **QA BUILD FOR THE SHORT TARGETED RE-RUN (801):** `voltcap-qa-5dd805b.apk`, SHA-256 `224e324b1cea7baed3f646d66cbc3f00a89e3031ac58a3187badd8c63fced28d`,
commit 5dd805bf (all CI green), pinned on `claude/qa-apk-pins` / `release-qa-5dd805b/`, ledger `qa-801-5dd805b`; packet
**`docs/claude/hw_handoffs/20261201-5dd805b.md`** (`recheck pages` on KONKR + RP Classic; owner-only checks in
`docs/qa-evidence/hw-20261201-ca32d9a/OWNER_CHECKS.md`).

(Superseded) **FROZEN QA BUILD FOR THE S1 / S2 RE-RUN 2 (798):** `voltcap-qa-ca32d9a.apk`, SHA-256 `3aecdf4669b612715551cb7d42af403a3a3aaf72fcc6fcbf55aa8d26c879b54d`,
commit ca32d9a2, CI run 46625298530 (all 4 checks green), pinned on `claude/qa-apk-pins` / `release-qa-ca32d9a/`, ledger `qa-798-ca32d9a`;
packet **`docs/claude/hw_handoffs/20261201-ca32d9a.md`** (re-run checklist + owner-only checks). Full unit suite 5 291 / 0 failures.
From here: no unrelated changes; only fixes for defects the hardware sessions find.

(superseded, kept) **QA BUILD FOR THE S1 / S2 RE-RUN (796):** `voltcap-qa-a71d094.apk`, SHA-256 `8a81ec767129167133459cdbe11a1b48113c679187281c30e9c68988f6ec79da`,
commit a71d0948, CI run 46590899193 (all checks green), pinned on `claude/qa-apk-pins` / `release-qa-a71d094/`, ledger `qa-796-a71d094`
(adds the 795c fix D433 to fdc18e5, which it supersedes);
packet **`docs/claude/hw_handoffs/20261201-a71d094.md`** (with the re-run checklist); runbook `docs/claude/HW_VALIDATION_RUNBOOK.md`.
It is the frozen 93473b9 build plus only the fixes for the S1 / S2 findings. Earlier: frozen 794 build 93473b9 (tested 1 Dec, 795 / 795b).

| Session | Device | One command (Git Bash, project root, after the guarded install) | Covers | Owner, by hand |
|---|---|---|---|---|
| **S1** | KONKR (GT78, `BW0306N230000845`) | `sh tools/qa/tools/sb2run.sh BW0306N230000845 s1konkr "core extra pages fill cold"`; when time allows `"all1 all2"` | A2 (HW-30, HW-31, HW-35 stills), A3 (HW-41), G1-G4, Disc View, D352, D399 header, D138, D24 | screenshots ~6 min; physical controller ~3 min (A5 D252, contextual reveal, hotkey, Settings card); HW-32 alignment choices by D-pad ~3 min; watch the Fill videos ~1 min |
| **S2** | RP Classic (`MC94516AQF091001112`; + RP Nova `d3641c41` if connected: `core`) | `sh tools/qa/tools/sb2run.sh MC94516AQF091001112 s2rpc "core extra pages fill pop13 d64 cold"` | A2, A3, **A4 (D342 homecut)**, HW-18 popup gate, D64, D24, D399 Details key, 2.0 glide frame pacing | screenshots ~6 min; D67: place a big logo in Edit Home (QA app), leave edit mode - it stays clear of the games row ~1 min |
| **S3** | AYN Thor (`3140972f`) | `sh tools/qa/tools/sb2run.sh 3140972f s3thor core`, then guided | HW-41 on the top screen; HW-19 / HW-26 dual screen (guided); then the pinned AutoTDP APK for HW-38 (read-only) + HW-39 (simulated) - **separate PR #25, no real clocks (HW-40 not approved)** | dual-screen look ~4 min |
| **S4** | Flip 2 (`2037b27d`), Odin 2 Portal (`b92036fb`) | Flip 2: `... 2037b27d s4flip "core pop13"`; Odin: `... b92036fb s4odin core` | D332 (Flip 2 x1.3 popup gate), HW-41 coverage, HW-6 | screenshots ~4 min |

Each suite is its own task under the 15-minute cap (the scripts stop themselves at 15 min); a session's suites run one after
another unattended - S2's full list is about 60 min of device time, of which the owner's part is the ~7 min in the last column.
Split a session across days if wanted: any suite can be run alone.

### What runs without the owner (all suites)
`sb2run.sh`: guard.js `check-target` (USB serial = ro.serialno, not a TV / Google TV Streamer, a known handheld) and the QA app
installed - else nothing is pushed or pressed; LF-clean push; every suite in the QA app only (settings snapshot saved and restored,
preview / fixture library, launches blocked, keys only while the QA app is resumed - else ABORT with nothing pressed); grading
on the PC into `qa-out/<run>/RESULT.txt` (one PASS / FAIL / INFRA line per check, exit 0 = all PASS; a missing or skipped item is
INFRA / SKIP, never PASS); the production app's install state read before and after (read-only) - FAIL if it changed.

| Release check | Suite | Graded by |
|---|---|---|
| A2 HW-30 pages (Pocket camera / Pocket classic) | `pages` | p2grade.py - the walk (796, D426) + owner glance at the pages |
| A2 HW-31 Fill the row | `fill` | focuscheck.py with the row's game count (+ owner watches the video) |
| A2 HW-32 alignment setting | - | owner, D-pad (~3 min; a settings walk with visual judgement) |
| A2 HW-33 / HW-35 stills (Pocket Quest strip, Night / Bar names) | `core` | homecut.py + owner glance |
| A3 HW-41 Status Bar 2.0 | `core`, `extra`, `all1/all2` | runcheck --stills, statuscheck.py + owner glance |
| A4 D342 home texts at x1.3 (RP family) | `core` on RP Classic / Nova | homecut.py |
| A5 D252 first D-pad press after a touch | - | owner, physical controller (1 min) |
| HW-18 / D332 popup gate | `pop13` (`pop10`), batches of 10 in fresh QA processes (796, D427) | popclip.py, badgecheck.py |
| D352 badges / G1-G4 / Disc View / D399 header | `core`, `extra` | badgecheck.py + owner glance |
| D64 / D24; 2.0 glide frame pacing (RP Classic) | `d64`, `cold` | samples in the evidence note; gfxinfo summary of 8 cluster changes |

Not in any session without a separate owner GO: HW-40 (real clocks), anything on the production app.


## Owner gallery findings 30 Nov (evening) - investigation log
| Finding | State | Evidence so far |
|---|---|---|
| G1 Rental shop x1.0: 3 games on 3 shelves | **Owner 1 Dec: PASS on the device (populated).** **Harness (renderer) artefact - evidence below; the shelf-count change is real and approved** | Status Bar 2.0 gives KONKR x1.0 12 dp more height, so the shop uses 3 shelves (`maxHeight >= 380 dp`, as on Odin / RP Classic today). The missing cases are a renderer artefact. `Case3DIsolation792RoboTest` (VOLTCAP_CASEDIAG): 12 real-art Case3D cases placed by a **layout offset** all draw (806-1 712 lit px each). The same cases moved by a **graphics-layer translation** (the shop / box / shelf code - it keeps the camera glide off the layout pass) draw only the untranslated one. Robolectric's software canvas drops Case3D's perspective drawing (setPolyToPoly on the native canvas) inside a translated layer. Also ruled out: the harness's throwaway render, Coil's cache size, cache eviction. Device records show these cases drawn (D86: two copies of a Box case for a few frames; D109: Box cases timed loading on the Pocket Classic). **No app change.** Hardware confirmation in S1 (screenshots below). |
| G2 Cardboard box / Game shelf without game objects | **Owner 1 Dec: PASS on the device (populated).** **Same renderer artefact as G1** | Box: the cases' shadows (plain draws) show, their perspective bodies don't. Shelf: the same. Populated previews need the device: S1 screenshots. |
| G3 TV room / Magazine console name clipped | **fixed in code (792)** | it was a rule-11 slide caught mid-way in a still frame. Now Night's 779 pattern: the whole name where it fits, else the console's short name, whole and still; the full name stays the accessible name. TV sticker + Magazine kicker. |
| G4 Disc station: Chrono Trigger as a "Super Nintendo CD" | **Verified 1 Dec: owner PS2 DVD-ROM + Android app Disc View; Claude (KONKR, the QA app's own dump, LEVEL 1) Game Boy cartridge Disc View, PS1 CD-ROM - docs/qa-evidence/hw-20261201-ca32d9a/g4disc/.** **fixed in code (794, owner decision): "Disc View" for cartridge games, real formats kept for disc games** | The layout's design (update 147) is one disc player: "a plain CD with its label for cartridge games and apps". Update 159 already never prints a cartridge's photo on a disc (it prints the cover). The only inaccuracy is the chip "On CD" for cartridge consoles (`discKind`). Proposal: say the real medium ("Cartridge", "Game card") while the player keeps its disc metaphor. Not changed - owner decision. |
| Box marking border | **done (792)**: rule alpha 0.26, 1 dp | |
| Live tiles category contrast | **fixed in code (792)** | neighbouring category words and the "+N" hint 38 % -> 60 % of the ink (~2:1 -> ~4:1 on the pale backdrop) |
| D64 idle video pause on weak devices | **fixed in code (792)**, measure in S2 | default ON only while no choice is saved, on weak handhelds (MemoryBudget.small or a Retroid Pocket Classic); explicit choices untouched; the same MediaPlayer is paused and resumed (no decoder recreated); stronger devices unchanged. WeakClipsD64Test. S2: gfxinfo + battery over 2 min idle, on vs off |
