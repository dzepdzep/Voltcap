# VoltCap - canonical development handover

**Everything still to finish (0.7.1 and every deferred request): `docs/claude/VOLTCAP_COMPLETION_CHECKLIST.md` (owner 2 Dec 2026).**

**Read this first in every new session**, then CLAUDE.md, then the newest SUMMARY.md entries for the system you touch.
This file is the one place that says where development stands. HANDOFF.md, COWORK_HANDOFF.md and CURRENT_TASK.md are the
history behind it. **Update this file at the end of every work session** (owner, 30 Nov 2026: "Maintain this handover
continuously").

Legend: **[V]** verified in the repository / GitHub / an owner message in this session · **[A]** assumption or inference -
check it before relying on it.

---

## 1. Project state (30 Nov 2026; S1 / S2 hardware results 1 Dec; re-run on fdc18e5 1 Dec; cloud fixes 798; re-run 2 on ca32d9a 1 Dec; cloud fixes 800; local 801)
- **[U] 31 Dec 2026 - 839 + 840 (cloud, `claude/sleepy-darwin-fo12qy`; not merged, owner reviews first):** 839 general windows follow every layout - `WindowLook.Style.LAYOUT`, `layoutWindowSeed` (GameWindow.kt) -> `layoutWindowTokens` (WindowLook.kt), test `WindowFamilies838RoboTest` (`VOLTCAP_WINDOWS=1` -> `app/build/windows838/`). 840 seven more companions - `ui/LowerCompanions3.kt`, mapping in `HomeLayout.companion` (LowerCompanions.kt), test `Companion838RoboTest` (`VOLTCAP_COMPANION=1` -> `app/build/companion838/`). Preview pictures are never committed (real covers); re-make them with those env vars. Hardware: HW-61.
- **[U] 31 Dec 2026 - 838 (cloud, `claude/sleepy-darwin-fo12qy`; not merged, owner reviews first): lower-screen companions + three second-screen modes** - `ui/LowerCompanions.kt` / `LowerCompanions2.kt`: `LowerCompanion` (16), `HomeLayout.companion`, `lowerPickFor(layout, mode, picks)` (companion name / `SCENE` = the 837 half / `DASH`), `LowerPart` (STATUS, MUSIC, GAMES), pieces `CSplit`, `CList` (only rows that fit are made), `CRow`, `CKeys`, `CBottom`, `CTile`, `LowerRead` (scrolling text, pad up / down). `Features`: `secondMode` (derived: `second_own_half` off = DASHBOARD; `second_mode` tells ADAPTIVE / CUSTOM), `secondPerLayout`, `secondParts`. `lowerCtx()` wires every action incl. new `manual` / `music` / `vault`. A new companion: add the enum value, its composable in `LowerCompanionBody`, a key test in `Companion838RoboTest`. Pictures: `VOLTCAP_COMPANION=1` -> `app/build/companion838/`. HW-61 open.
- **[U] 31 Dec 2026 - 837 (cloud, `claude/sleepy-darwin-fo12qy`; not merged): a scene for each layout's second-screen half** - `ui/LowerScenes.kt`: `lowerStage` (44 layouts; the 3 walls of covers by `lowerWallDress`: TV set + console, crate + record, cabinet, shelf, carton, disc, chip ...) and `lowerBackdrop` (20), still, in the half's look; set dressing only (R25: no media model touched). Cloud only - HW-60 step 9.
- **[U] 31 Dec 2026 - 836 (cloud, `claude/sleepy-darwin-fo12qy`; not merged): every layout's own second-screen half** - 47 layouts draw a lower half on the second screen in their game window's look (`ui/LowerHalf.kt`, `lowerLookFor`; SPLIT / BANNER / LIST / GRID), touch and SecondPad; the dashboard one key away; Settings > Screens > "Second screen matches the layout" (on by default). Cloud: tests and pictures only - **never run on a second screen: HW-60 blocks its release.** Also D618: 835's two-line achievement descriptions cut the first achievement at x1.3 on the smallest handheld (CI caught it) - fixed (`winAchRestLines`). **After touching the game windows' pages run `*AchFirstRow*` in the cloud before pushing; it is not in the quick subsets.**
- **[V] 31 Dec 2026 - 835 (cloud, `claude/sleepy-darwin-fo12qy`, on `main` after PR #31; not merged): whole-UI review** - every Settings page, all 53 homes, every game window and the R1 panel drawn in the cloud and looked at; fixed D607 (a picture link that fails: the console's picture and the name in every layout, `StyleArtFailed` fed by `SlotImage` / `HeldImage` / the 3D loader, read by `StyleCtx.cover / wide / backdrop`), D608 (Side menu facts), D609 (Settings wording); then on the owner's word ("use favorite and fix the rest too") D610 (one spelling on screen: Favorite), D611 (`CoverCase(title)`: the name in a case without a cover), D612 (Settings header blurb fits), D613 (Arctic: `OwnClock.Mark`), D614 (`WIN_ACH_REST_LINES` = 2), D615 (side menu entry fits), D616 (`circuitLabelSp`), D617 (Record crate's track list row measured with its padding). Hardware: HW-59. SUMMARY.md Update 835.
- **[V] 2 Dec 2026 - 809 (local PC): R0b re-run on the 808 build + owner checks automated** (docs/qa-evidence/hw-20261202-8baf13a/README.md). Fixed on hardware: D446, D447, D449, D450; D445 on the KONKR (a new instance on the RP Classic Bar: unfocused 'WWE SmackDown' plate cut). Still FAIL: **D448** (Storage save line cut by 18 px). Owner checks automated, all PASS: D252, reveal (hook), hotkey, settings card, HW-32 alignment, D67, Dashboard Fill video. New: D451-D456. Owner only: D410 / D411 design approval (gallery), D449 glance, the D445 grader-part decision, optional physical controller plug; Thor R3 NOT TESTED. Next: cloud fixes for D445 (RP Classic) / D448 (+ D452-D455), then a short re-run.
- **[V] 1 Dec 2026 - 806 (cloud): Status Bar 2.0 REPLACES the original status bar (owner correction)** - switch + old band removed, settings migrated,
  parity / rollback in `docs/claude/STATUS_BAR_2_REPLACEMENT_806.md`. **806 QA build (release-candidate code):** `voltcap-qa-8e8b677.apk`, SHA-256 `dc147014f8214d242933b9349f544799aafbd1840dba5f2a46ac02a2e3dd11ee`, 0.7.1-qa (82), commit 8e8b677 (all CI green), pinned `claude/qa-apk-pins` / `release-qa-8e8b677/`, ledger `qa-806-8e8b677`; packet **`docs/claude/hw_handoffs/20261201-8e8b677.md`** (R0 re-run + owner checks). Rollback: 804 / `release-qa-5b5f4e2/`. Next: the R0 re-run (local session) + owner checks.
- **[V] 1 Dec 2026 - 805 (cloud): v0.7.1 release prepared, NOT merged or published.** Candidate = QA build 806 (804 + 806) + version 0.7.1 / 82.
  Plan + open checks R1-R6: **`docs/claude/RELEASE_0.7.1_PLAN.md`**; notes `docs/claude/RELEASE_0.7.1_NOTES.md`; checklist reconciled. Open: owner checks (R1),
  A6 / D271 long-name run on the KONKR (R2, `long271`), Thor (R3), PC release build (R4), install over 0.7.0 (R5, owner-approved), owner's merge / release GO.
- **[V] 1 Dec 2026 - 801 (local PC session, on the cloud's 800 - the owner chose to build on it):** D418 as the owner chose ("More room" - a
  small square tile without art drops the console badge and its band), D436's last step (no word broken past the 78 % condense
  limit), D441 hardening (one never-throwing rule for all eight meters), D434 (badgecheck own-tile rule); the owner's review of the
  re-run 2 files recorded (docs/qa-evidence/hw-20261201-ca32d9a/README.md) and the owner's hands-on checks prepared (docs/qa-evidence/hw-20261201-ca32d9a/OWNER_CHECKS.md,
  `tools/qa/tools/ownerprep.sh`). One consolidated QA build (section 3) replaces 800's for the short re-run.
- **[V] 1 Dec 2026 - 800 (cloud):** D441 crash fixed first (unit test fails on ca32d9a's code), then D436 (Hero), D418 (Twin icons tile names),
  D408 x1.3 (Green core labels: new shared TrackedFitText), D422 MENU stills back, QA tooling D442 / D443, new `recheck` suite; D444 (other layouts'
  sliding labels) recorded for the owner's triage. One new QA build for a SHORT re-run (section 3 and the newest packet).
- **[V] 1 Dec 2026 - S1 / S2 RE-RUN 2 on the frozen 798 build ca32d9a (APK 3aecdf46)** (local PC, LEVEL 1, QA app only, guarded install; production
  vc81 unchanged on both; QA settings restored). Canonical results **`docs/qa-evidence/hw-20261201-ca32d9a/README.md`**.
  - Fixed on hardware: D414 Bar (RP Classic), D437 Terminal, D433 Hub, D408 at x1.0, QA tooling D438, D440b; popup gate x1.3 + x1.0 **53 / 53** (RP Classic);
    HW-31 6/6 both; HW-30 KONKR PASS x1.0 + x1.3. **D439 closed:** after compiling the QA package the RP Classic starts in 1273-1315 ms (= 93473b9).
  - **New, high: D441 - the QA app crashes on the Pocket camera pages on the RP Classic** (cameraMeterCells, `coerceIn(1, cells - 1)` with one cell);
    the crash put the home app (the owner's Voltcap) in front - guards stopped, nothing pressed. D442 / D443 QA tooling.
  - Still FAIL: D436 Hero (both), D418 Twin icons names (by eye), D408 x1.3 panel. NOT TESTED: D421 on the RP Classic (D441), D422 (MENU page not captured).
- **[V] 1 Dec 2026 - 798 (cloud):** fixes for every re-run FAIL / new finding (D408 reachability, D414, D418, D421, D422, D436, D437; QA tooling
  D435 selftest, D438, D440a / b; D439 analysed + A/B protocol) in one new QA build (section 3). All awaiting the hardware re-run.
- **[V] 1 Dec 2026 - S1 / S2 RE-RUN on the 796 build fdc18e5 (APK fc86cc9b)** (local PC, LEVEL 1, QA app only, guarded install; production vc81
  unchanged on both; QA settings restored). Canonical results **`docs/qa-evidence/hw-20261201-fdc18e5/README.md`**.
  - Fixed on hardware: D409, D412, D413, D415, D416, D417 (KONKR), D419, D420, D430, D431 (RP Classic popup gate x1.3 **53 / 53**), QA tooling D424, D426, D427; HW-31 6/6 both.
  - Still FAIL: D414 Bar x1.3 (RP Classic), D418 Twin icons tile name, D421 ORDER key ('ORDE / R / SET', RP Classic x1.3), D422 Green core menu cut (RP Classic x1.3).
  - New: D436 Hero x1.3 words broken (both), D437 Terminal x1.3 row cut (RP Classic), **D439 RP Classic cold start +45 % (1.81-1.86 s, KONKR flat)**,
    D435 qafresh race (QA tooling, fixed locally in qafresh.sh - cloud: selftest), D438 statuscheck false FAIL on a scaled cluster, D440 selftest hangs on Windows / RP Classic core over the cap / glide sample.
  - NOT TESTED: D408 (Green core opened on MENU, not GAMES), D418 badges, D433 (fix after this build), owner-only checks.
- **[V] 1 Dec 2026 - S1 (KONKR BW0306N230000845) + S2 (RP Classic MC94516AQF091001112) ran on the frozen QA build 93473b9**
  (local PC session, LEVEL 1, QA app only, guarded install; production unchanged on both; QA settings restored). Canonical results:
  **`docs/qa-evidence/hw-20261201-93473b9/README.md`**. In short:
  - PASS: HW-31 Fill 6/6 on both; RP Classic popup gate x1.3 batches 2 + 3 (20/20); G1 / G2 cases drawn; G3 / G4 / D399 header (KONKR);
    D24 cold start on the KONKR ~0.4 s; production install unchanged in every run.
  - **FAIL -> fixes needed before a new frozen build:** D408 (2.0 cluster over Green core's GAMES header, RP Classic), D409 (Bubbles
    crowded x1.3 cluster off the screen edge), **D342 reopened** = D412-D417 (x1.3 home texts: Arcade, Cardboard box, Bar, Resume,
    Bubbles, Art library, Card binder), D418 (Twin icons badge / name clip), D419 (Grid badge over title), D420 (Side menu window 'PS2'),
    D421 (HW-30 Pocket camera ORDER key slides on the RP Classic x1.3), D430 (Box / Panels window 'Save sync is not set up' cut), D431 (Cinema window fact not shown, low contrast). RP Classic popup gate x1.3: 48 / 53 PASS; x1.0: 51 / 53 (D433 Hub name over the progress pill, D434 Consoles badges). D432 Pocket classic Start key size differs from Info. HW-41 touch check PASS (KONKR). Suspect: D410, D411, D422.
  - Still open: D24 on the RP Classic (~1.27 s cold start), D64 not measurable with the fixture (no clip).
  - **QA tooling fixes first (D424 is a false-PASS risk):** D424 second preview session falls back to Classic (sb2run extra / d64
    after core captured Classic and still said PASS; runcheck must check homeLayout; restart the QA process between suites), D425 fill
    after pages lands on the picker, D426 pages never graded (no manifest), D427 RP Classic gate halves exceed 15 min (use batches of
    10), D428 Terminal frame UNKNOWN, D429 owner PC `python3` = Store stub. D423 safety event: Android's "Use USB for" dialog took the
    focus on the RP Classic (guards aborted, nothing pressed; production then in front, untouched).
  - NOT TESTED (owner away): A5 / D252 physical controller, HW-41 controller reveal / hotkey / settings card, HW-32 alignment, D67,
    Fill video watch, off_x10 "looks as today" glance; (The RP Classic popup gate finished after Claude tapped CANCEL on the USB dialog at the owner's request.) Flip 2 / Odin / Thor / Nova not in this session.
- **[V] PHASE: final hardware validation and release preparation (owner, 30 Nov).** QA build FROZEN at 93473b9 (section 3);
  no unrelated changes; nothing merged / released / installed on production without the owner's explicit approval; AutoTDP
  (PR #25) separate, HW-40 not approved.
- **[V]** VoltCap is an Android game launcher for handhelds.
  - Kotlin + Jetpack Compose, single module `:app`, package `com.shelf.launcher`.
  - User-facing name: Voltcap. QA app: `com.shelf.launcher.qa`.
- **[V]** `main` = tag **v0.7.0** = `db44e5c4` (released 26 Nov 2026, versionCode 81). It is protected and unchanged.
- **[V]** Development is cloud-first (Claude Code on the web).
  - The owner's Windows PC is used only for USB ADB on real handhelds and for release signing.
  - Workflow: `docs/claude/CLOUD_DEVELOPMENT.md`, `docs/claude/LOCAL_ADB_HANDOFF.md`.
  - Hardware packets: `tools/cloud/hw_handoff.py` -> `docs/claude/hw_handoffs/`.
- **[V]** The old hourly scheduled task is **paused** (owner, 29 Nov).

## 2. Open PRs and branch dependencies

| PR | Branch | Base | Head | CI | State |
|---|---|---|---|---|---|
| [dzepdzep/Voltcap#24](https://github.com/dzepdzep/Voltcap/pull/24) | `claude/beautiful-edison-au83l0` | main | b6fb9b5c | green | draft. Visual stabilisation (770a-779), Smart-art-free. HW-30..33, HW-35 open |
| [dzepdzep/Voltcap#25](https://github.com/dzepdzep/Voltcap/pull/25) | `claude/autotdp-audit` | main | 084ccc35 | green | draft. AutoTDP / Heat Guard / one performance-control scope. **Tuner frozen** |
| [dzepdzep/Voltcap#26](https://github.com/dzepdzep/Voltcap/pull/26) | `claude/statusbar-2` | `claude/beautiful-edison-au83l0` | see SUMMARY 791 | see the PR | draft. Status Bar 2.0 - **the only status bar since 806** (owner 1 Dec). **Depends on PR #24** |

Branches without a PR that are still alive:
- `claude/smart-art-fallback`: Smart Artwork (As designed default; QA APK eb808d13). Paused.
- `claude/gb-geometry-proto`: GB / GBC / GBA physical-model prototype. Not approved, isolated, never merged into production geometry.
- `claude/pixel-font-descent-exp`: D403 font metrics experiment. Waiting for the owner.
- `claude/native-runtimes`: Switch runtimes. Contracts must be re-verified before any rebase.
- `claude/v0674-play-anchor`, `claude/v0674-pixel-font`, `claude/pixel-font-small`, `claude/v0674-badges`: owner decisions pending (ROADMAP_POST_070.md F).

Older PRs (#3, #12, #13, #22) and pre-0.6.72 branches are history. Leave them untouched.

## 3. Pinned build artifacts
- **[V] AutoTDP QA APK (PR #25):**
  - commit `89c0750a2a3cc0fdb984eff65b995bd2c9dc967d`; run 46410389283;
  - artifact `qa-device-apk-89c0750a…`;
  - APK SHA-256 `1178d5459b676b6a67afdc617e8ba3903e0e29ef73db47192ebe93501ae1f8da` (re-downloaded and checked 30 Nov);
  - signer 4d133dde (pinned QA key);
  - packet `docs/claude/hw_handoffs/20261130-89c0750.md`.
  - The later commits a8c55ebb and 084ccc35 are docs only.
  - **The artifact expires 14 Dec 2026.** Re-run the workflow on 89c0750a before then if HW-38 / HW-39 haven't run.
- **[V] FINAL VERIFIED QA APK (804):** commit `5b5f4e2c9188fad14a050bbd95606e03e45419f8` (run 46724174640 QA app + 46724174696 source-check, all green:
  6 032 tests ended, 0 failed), APK SHA-256 `aaec37ce15d6e77851cf42f32d4589914a2f6dae9de235cadcfbc95c300407ea`, pinned `release-qa-5b5f4e2/` (blob re-hashed),
  ledger `qa-804-5b5f4e2`, packet `docs/claude/hw_handoffs/20261201-5b5f4e2.md`. KONKR `recheck` PASS; RP Classic popup gate + badges x1.0 / x1.3 on
  Consoles + the Twin layouts PASS (docs/qa-evidence/hw-20261201-5b5f4e2/). = 803 + a roomy Twin tile keeps no corner chips. Artifact expires 15 Dec 2026.
- **[V] Superseded (kept) - VERIFIED QA APK (803):** commit `b586656e` (803 `6db2103e` + the cloud's 802 docs; run 46704523168 QA app + 46704523095 source-check, all
  green: 6 032 tests ended, 0 failed), APK SHA-256 `f45ca69b36045e8f0d137a0c82a9e7fd9707ebc6a36d1ab2f8e36f4e814c7094`, pinned `release-qa-b586656/`
  (blob re-hashed), ledger `qa-803-b586656`, packet `docs/claude/hw_handoffs/20261201-b586656.md`. KONKR + RP Classic `recheck` all PASS
  (docs/qa-evidence/hw-20261201-b586656/). Artifact expires 15 Dec 2026 (the pin keeps it).
- **[V] Superseded (kept) - QA APK for the SHORT TARGETED RE-RUN (801):** commit `5dd805bf6708b6ee71ca8ff3d8d76c395344e615` (run 46684437462 QA app + 46684436711
  source-check, all green: 6 028 tests ended, 0 failed), APK SHA-256 `224e324b1cea7baed3f646d66cbc3f00a89e3031ac58a3187badd8c63fced28d` (signer 4d133dde),
  pinned `release-qa-5dd805b/` (blob re-hashed after push), ledger `qa-801-5dd805b`, packet **`docs/claude/hw_handoffs/20261201-5dd805b.md`**
  (`recheck pages` on both devices). Artifact expires 15 Dec 2026 (the pin keeps it). = ca32d9a + the cloud's 800 (never pinned) + 801.
- **[V] Superseded (kept) - FROZEN QA APK for the S1 / S2 RE-RUN 2 (798):** commit `ca32d9a2362f38aa7e5f2b33e8b060a5956a45d2`, run 46625298530 (all 4 CI checks green),
  APK SHA-256 `3aecdf4669b612715551cb7d42af403a3a3aaf72fcc6fcbf55aa8d26c879b54d` (signer 4d133dde), pinned `release-qa-ca32d9a/` (blob re-hashed after push),
  ledger `qa-798-ca32d9a`, packet **`docs/claude/hw_handoffs/20261201-ca32d9a.md`**. Artifact expires 15 Dec 2026 (the pin keeps it).
- **[V] Superseded (kept) - QA APK a71d094 (796):** commit `a71d09488bb2184aed725f9ceb01fced9bce4851`, run 46590899193 (all CI green), APK SHA-256
  `8a81ec767129167133459cdbe11a1b48113c679187281c30e9c68988f6ec79da`, pinned `release-qa-a71d094/`, ledger `qa-796-a71d094`, packet
  `docs/claude/hw_handoffs/20261201-a71d094.md` (fdc18e5 + the 795c fix D433).
- **[V] Superseded (kept) - QA APK fdc18e5:** commit `fdc18e5b017558b15427c1f9c6da12db9455ffea`, run 46573522265 (all CI green),
  APK SHA-256 `fc86cc9b6791342be4e5797ddaddc6e316825efa8345b59ddfa418cd01c4b1e4` (signer 4d133dde), pinned on `claude/qa-apk-pins` /
  `release-qa-fdc18e5/` (blob re-hashed after push), ledger `qa-796-fdc18e5`; packet `docs/claude/hw_handoffs/20261201-fdc18e5.md`.
  = the frozen 93473b9 build + the fixes for the S1 / S2 findings only.
- **[V] Tested 1 Dec (795 / 795b) - FROZEN QA APK for final hardware validation (791-794):** commit `93473b9ba971199182390aa71d7a2f235a0a7fc1`, run 46509450873
  (all CI green), APK SHA-256 `2a01932dcc35d7ceb9ab280b87cf2a1421eba0e8c1d75e23cedbbb6bb989ff52` (signer 4d133dde), pinned on
  `claude/qa-apk-pins` / `release-qa-93473b9/` (blob re-hashed after push), ledger `qa-794-93473b9`; packet
  `docs/claude/hw_handoffs/20261130-93473b9.md`; runbook `docs/claude/HW_VALIDATION_RUNBOOK.md`.
- **[V] Superseded (kept) - consolidated S1-S4 QA APK (791-793):** commit `a12d51c92690a5cd421601a3123f617e8dbcf725`, run 46496574439,
  APK SHA-256 `7204951ea33db0e9b76e8c00b5168a3fee7f606ef82bef2ee33c5a94b8267e1e` (signer 4d133dde, guard.js check-apk allowed),
  pinned on `claude/qa-apk-pins` / `statusbar2-a12d51c/` (blob re-hashed after push); packet `docs/claude/hw_handoffs/20261130-a12d51c.md`.
  The earlier ff83bf4 pin (`statusbar2-ff83bf4/`) and the AutoTDP pin stay unchanged.
- **[V]** PR #24 QA APK: 0748fb0a (run 46369071920), packet `20261130-3a71646.md`.
- **[V]** Smart Art QA APK: eb808d13 (run 46366082227).
- **[V]** `[qa-apk]` in a head commit message makes CI build and sign the QA APK (signer 4d133dde). Real release keys never go into the cloud.

## 4. Owner's established requirements (verified)
- **Hard limits:**
  - No merge, tag, release or production install without the owner's explicit GO.
  - Keep PRs in draft.
  - Never delete user data.
  - Never touch `com.shelf.launcher` (production) on a device; only the isolated QA app (Level 1, CLAUDE.md).
  - USB ADB only, never wireless.
  - **Never target the Google TV Streamer for ADB testing** (owner, 30 Nov).
  - Never expose ADB to the internet.
- **Evidence:** cloud renders, simulations and automated tests are never presented as hardware evidence. Label evidence CLOUD RENDER / SIMULATED / QA / PRODUCTION.
- **Tests:** never weaken a test to get green. If an intentional design change needs a test changed, say exactly why, and keep equal or stronger coverage.
- **Text and layout:**
  - Rule 11: no truncated text.
  - Rule 14: a category change never reloads the shell.
  - R26: popup geometry gate.
  - R25: reference-first physical media.
- **Settings:** new preferences go into SettingsScopes (`voltcap_features` is backed up as a whole). Preserve existing settings and artwork choices. No silent visual change for existing users: new looks are opt-in or behind a preview until approved.
- **Vision (owner, 30 Nov):** a premium, console-inspired launcher with:
  - exceptional customisation, performance and controller-first usability;
  - smooth, stable animations without flicker;
  - real retail artwork, not generic monochrome stand-ins;
  - consistent typography and popups;
  - predictable focus;
  - per-console customisation and layout overrides;
  - reliable dual screen;
  - strong performance on weak handhelds;
  - backwards compatibility.
- **Target devices:**
  - Retroid Pocket Classic, Retroid Pocket Flip 2;
  - AYN Odin 2 Portal, Odin 3, Odin 3 Ultra;
  - KONKR handhelds (GT78 `BW0306N230000845`);
  - AYN Thor (`3140972f`, dual screen).

### Added 30 Nov 2026 (later messages)
- **[V] Final development and stabilisation phase:**
  - finish the launcher; stop expanding scope;
  - complete and polish existing features before new ones;
  - aim for a finished, stable release before **14 Dec 2026** only if technically realistic, never at the cost of safety, performance or quality;
  - work autonomously; stop only for hardware testing, design approval or an important decision;
  - report measurable progress.
  - The checklist: `docs/claude/RELEASE_COMPLETION_CHECKLIST.md`.
- **[V] Status Bar 2.0 requirements:**
  - native to each layout, never a generic overlay; keep every layout's identity;
  - no unnecessary reserved space;
  - few pills / outlines / shadows / heavy type; consistent icon sizes and hierarchy;
  - never obscure art, titles, navigation or controller hints;
  - no sudden shifts when battery %, controllers or notifications change; subtle, smooth, performant transitions;
  - contrast on bright and dark art without darkening the whole screen;
  - graceful crowding; usability over reclaimed space.
- **[V] Status Bar 2.0 customisation:**
  - per-layout overrides only where compatible;
  - a live preview;
  - Follow / Always / Minimal kept;
  - configurable reveal (default 4 s);
  - a conflict-free manual reveal;
  - battery + alerts in Channel / Pocket headers;
  - backwards compatible;
  - (superseded 1 Dec by the owner: 2.0 replaces the original bar in v0.7.1 - 806).
- **[V] Visual validation:**
  - real retail artwork and populated libraries ("empty layouts are not sufficient");
  - normal / crowded;
  - bright / dark art;
  - themes;
  - scale extremes;
  - screen sizes;
  - dual screen;
  - transitions;
  - battery / charging;
  - every placement and override.
  - Do your own critical review: don't report success because overlap tests pass.
  - Label reconstructed renders apart from screenshots of the real LauncherScreen.
  - Provide a downloadable ZIP organised by layout, and a summary table of all 53 layouts (placement, rationale, concerns).
- **[V] Overrides must not introduce overlaps or broken navigation.** The 240 ms animations must show no jitter and add no needless
  overhead. Both are checked by tests: StatusAudit790RoboTest override sweep, StatusMotion791RoboTest.
- **[V] Preserve the pinned AutoTDP QA APK before 14 Dec.** Done: branch `claude/qa-apk-pins` @ a9425f13 (exact bytes + provenance).
- **[V] Real retail artwork** is fetched for renders only (`tools/qa/tools/fetch_realart.py`, libretro-thumbnails). It is never committed or bundled (R25).
- **[V] Target devices:**
  - Retroid Pocket Classic, Retroid Pocket Flip 2;
  - AYN Odin 2 Portal, Odin 3, Odin 3 Ultra;
  - KONKR handhelds;
  - AYN Thor (incl. dual screen).
  - **Never the Google TV Streamer.**

### Owner approval 1 Dec 2026 - [V]
- `cmd package compile -m speed-profile -f com.shelf.launcher.qa` (the QA app's ART compile state only) is approved for the D439 cold-start
  A/B (HW_VALIDATION_RUNBOOK.md). Never on `com.shelf.launcher`, never a system-wide dexopt job.

### Owner decisions 30 Nov 2026 (evening) - [V]
- **Status Bar 2.0 general direction APPROVED.** v0.7.1 scope APPROVED subject to fixes + hardware validation. NOT authorisation to merge or release.
  - Memory card header shade: approved.
  - Twin desk paper slip: approved.
  - Cardboard box printed marking: approved, border more subtle (ink on cardboard, not a UI container).
  - Dashboard / Disc station / Layout Studio placement + spacing: approved.
  - Live tiles: placement approved; improve the category text contrast.
  - Magazine / Rental shop: spacing acceptable.
  - Don't force more space reclamation where it hurts composition.
- **Gallery findings to investigate and fix (owner):**
  - Rental shop x1.0: 3 games on 3 shelves vs several on 2 (after vs before).
  - Cardboard box / Game shelf: no game objects in renders.
  - TV room / Magazine: console name clipped (fix even if pre-existing: wrap / fit / proper handling, never cut letters).
  - Disc station: Chrono Trigger shown as a "Super Nintendo CD" - audit physical media accuracy before changing anything.
- **D64 APPROVED:** pause the idle gameplay video by default on identified weak devices (RP Classic first).
  - Resume smoothly on input.
  - Keep the setting; never overwrite an explicit user choice.
  - Don't recreate the decoder repeatedly.
  - Verify GPU / power / rendering savings.
  - Stronger devices unchanged unless evidence supports it.
- **Release scope v0.7.1:**
  - PR #24 in after validation.
  - PR #26 in, **Status Bar 2.0 replacing the original status bar** (owner correction 1 Dec; 806; preview switch and old band removed).
  - **PR #25 AutoTDP stays separate until HW-40 and all safety requirements are resolved - NOT abandoned, part of the completion plan.**
  - Smart Artwork: keep the default, experiments outside the release.
  - No unrelated integrations.
- **Stabilisation work list:**
  - D207, D109, D24, D271, D352, the art / title suspects;
  - audit the 85 not-closed defects (fixed / verified / open / hardware-dependent / duplicate / unreproducible / deferred with reason) - never close on automated checks where hardware evidence is required.
- **Hardware prep:**
  - S1-S4 automated through ADB where safe; the owner only for visual judgement, physical controller and what can't be automated.
  - Consolidate cloud fixes into ONE new QA APK + one handoff.
  - Preserve both pinned APKs.
  - No production data, no Google TV Streamer, no HW-40 real clocks without explicit authorisation.
- **Goal:** finished, not endlessly developed. v0.7.1 stable by 14 Dec if all gates pass. Deferred work (AutoTDP etc.) stays tracked.

## 5. Design decisions
**Approved:**
- Status Bar 2.0 general directions: **Integrated, Floating, Contextual** (owner, 30 Nov). Each layout still needs individual design attention.
- Owner's 30 Nov per-layout notes:
  - Arcade: keep the themed bar.
  - Cinema: subtle floating.
  - Cube: keep the composition and reclaimed space.
  - Night: keep it left-aligned.
  - Storage: keep the vertical-space gain.
  - Case flow: direction kept; validate with real art.
- Smart Artwork: As designed stays the default; Automatic / Crop are explicit choices.
- AutoTDP:
  - the target-detection fix (for QA, not release);
  - the R1 tile scope rules;
  - one performance-control scope across R1, the tiles, the notification and the overlay;
  - no arbitrary power clamp; recommend Balanced and show a hint, never auto-change.

**Not approved / rejected:**
- GBA prototype: improved, still not approved (front face prototyped, isolated).
- Every visual change in PR #24 still awaits the owner's visual approval.
- Real-clock / fan / thermal testing (HW-40): **not approved**.
- Any untested watchdog for real-clock recovery: rejected. Document the limitation instead.

## 6. Status Bar 2.0 (PR #26) - where it stands
See `docs/claude/STATUS_BAR_2_790.md` (design, per-layout reasons, checks) and SUMMARY 790 / 791.
- **State (791, PR #26 head ff83bf4a):** all 53 layouts designed, refinements per the owner's review, customisation, D342 fixed, full suite 5 272 / 5 272.
  Gallery + ZIP delivered for approval.
- **806: no preview switch any more** - 2.0 is the status bar; `status_v2_preview` is removed from saved settings by `Features.migrateStatusBar2`.
  Replacement record + parity table + rollback: `docs/claude/STATUS_BAR_2_REPLACEMENT_806.md`.
- Placement per layout: `HomeLayout.statusPlacement2()`.
- Per-layout overrides: `Features.statusV2Over`.
- Reveal time: `Features.statusV2Reveal`, default 4 s.
- Manual reveal: hotkey action "Show the whole status bar", unbound by default.
- Settings card: `ui/StatusBar2Settings.kt`, with a live preview.
- Native headers: Channel and the Pocket layouts show battery and alerts in their own header; Channel with its own "Status bar" option on floats the cluster (806).
- **Gallery harness:** `StatusGallery791RoboTest`.
  - Real retail art via `python3 tools/qa/tools/fetch_realart.py`; it is never committed.
  - `VOLTCAP_SBGALLERY=main|variants`.
  - `StatusAudit790RoboTest` v2 pass is the CI overlap / off-screen check.
- **Hardware:** HW-41 (queued).

## 7. AutoTDP (PR #25) - frozen
- No tuner change without hardware evidence and the owner's approval.
- HW-38 is read-only (frequency tables). HW-39 is simulated-only (TuneSim). They can run together in one short session.
- **HW-40 (real-clock recovery after process death without a service restart) is RELEASE-BLOCKING and NOT approved.** No mechanism restores clocks in that case: they stay until Home, a service start, a reboot or vendor software resets them.
- Keep:
  - the trusted-FPS requirements;
  - the recovery mechanisms (Tuner.start in onStartCommand, session overrides never persisted, Undo tied to game + session);
  - Underclock Off;
  - the power targets.

## 8. Hardware queue (docs/claude/HARDWARE_QA_QUEUE.md)
- **HW-41:** Status Bar 2.0.
- **HW-38 / HW-39:** AutoTDP.
- **HW-40:** blocked on the owner's GO.
- **HW-37:** GB caliper.
- **HW-30..35:** PR #24.
- **HW-34:** Smart Art.
- Older open items: HW-28, 26, 25, 24, 22, 21, 19, 18, 16, 15, 14, 13, 9, 8, 7, 6.
- Order agreed with the owner: PR #24 packet -> Smart Artwork -> GBA -> AutoTDP. Status Bar 2.0 is added after them [A: the owner hasn't ordered HW-41 yet].

## 9. Release blockers
**See `docs/claude/RELEASE_COMPLETION_CHECKLIST.md` (canonical: scope proposal, blockers A1-A9, functional, polish, future, progress).** Summary:
- HW-40: real-clock crash recovery (only if PR #25 ships).
- Owner visual approval of PR #24, and of PR #26 if it ships.
- `tools/release/PRE_RELEASE_CHECKLIST.md`: green build, tests, no open FAIL, no unverified claim.

## 10. QA requirements (summary; details in tools/qa/README.md, tools/qa/RULES.md)
- Run the unit tests / static checks the change touches: `python3 tools/qa/tools/static_checks.py app/src/main/java/com/shelf/launcher --strict`.
- After touching any QA tool: `python3 tools/qa/selftest/test_qa.py`.
- A bug fix gets a test that fails on the old code where practical.
- Only exit code 0 / PASS counts.
- Cloud build: `bash ./gradlew --no-daemon --max-workers=3 -PvoltcapCiWithoutDiscord=true :app:testDebugUnitTest`, with `ANDROID_HOME`, `VOLTCAP_CLOUD=1` and the Maven mirror (CLOUD_DEVELOPMENT.md). Run one Gradle at a time.

## 11. Outstanding work (beyond the PRs)
- `docs/ROADMAP_POST_070.md` holds the priority table:
  - V visual stabilisation;
  - D403 font;
  - E performance;
  - A-C Switch runtimes;
  - D PXPlay;
  - F backlog: Save Sync two-device, Thor dual-screen H13 / HW-19, play-anchor rule, badges, pixel font.
- `tools/qa/defects.json` holds the open defects (e.g. D407 hardware feel).

## 12. Decisions awaiting the owner (after 794)
Decided on 30 Nov: the 2.0 direction, the v0.7.1 scope, D64, the visual points, the consolidated hardware QA approach, and
"Disc View" for cartridge games on the Disc station (applied in 794). Still open:
1. **GO for the hardware sessions** S1-S4 (Level 1, QA app only) - everything needed is in `docs/claude/HW_VALIDATION_RUNBOOK.md`
   and the newest packet.
2. After the sessions: **GO for merge / RC / release** (never without it).
3. **HW-40** (real-clock AutoTDP): not approved; PR #25 stays separate.

## 13. Next recommended tasks (in order) - FROZEN QA BUILD: no unrelated changes from here
**R0 on 806 DONE 2 Dec (local PC) - docs/qa-evidence/hw-20261201-8e8b677/README.md:** prefs806, Fill 6 / 6 and the stills PASS on both; statuscheck only D410 / D411.
FAILs to fix or decide before the release: D445 (owner decision or more room), D446 (Green core header, cause not found), D447 / D448 (long-name windows),
D449 (Arcade cabinet screen), **D450 (new with 806: the status bar's controller touch target in windows)**. Thor (R3) NOT TESTED. Owner R1 open.
**809 (2 Dec, cloud) supersedes 808 (never run): D445-D450 resolved to the owner's rules** (SUMMARY 809; defects.json `audit_809`) -
one QA build, pinned, and a short KONKR + RP Classic packet in `docs/claude/hw_handoffs/` (also `owner` and `cmp410` suites). Owner
decisions open: D410 / D411 (sheets sent), D447 on the KONKR (MAKER in view at rest needs a different Night panel), the physical owner
checks (HW-41 reveal / hotkey / Settings card with a pad, D67).

**State: final hardware validation and release preparation.** The QA build is frozen (the packet names it). Only fixes for
defects found in the hardware sessions go in, each as its own reviewed change, followed by one new consolidated QA build.
0. **(1 Dec) DONE in the cloud - 796:**
   - the QA tooling D424-D429;
   - the app FAILs D408 / D409 / D412-D422 and 795b's D420 Cube / D430 / D431, each from the device dumps;
   - HomeCut342RoboTest made to catch the device's class: it fails on 93473b9, passes now;
   - one new consolidated QA build - see section 3 and the newest packet.
   **DONE 1 Dec (local): S1 / S2 re-run on fdc18e5 - docs/qa-evidence/hw-20261201-fdc18e5/README.md.**
   **DONE 1 Dec (cloud) - 798:** D414 / D418 (name plate size + lines from its height), D421 (ORDER key), D422 (Green core panel label / sub),
   D436 (Hero whole words), D437 (Terminal width cache), D408 made reachable (`voltcap_test_gcpage GAMES`), QA tooling D438 / D440a / D440b,
   D439 analysed (compile state recorded per cold sample, stall stacks pulled, A/B protocol in the runbook), D435 selftest; one new
   consolidated QA build - see section 3 and the newest packet. **DONE 1 Dec (local): the S1 / S2 re-run 2 on it - docs/qa-evidence/hw-20261201-ca32d9a/README.md.**
   **DONE 1 Dec (cloud) - 800:** D441 (crash, with a unit test that fails on ca32d9a), D436, D418 names, D408 x1.3 panel, a MENU-page Green core still
   for D422, D442 / D443 (homecut plate / label rules, `hw_handoff.py --build`, art reader, dump retry), `recheck` suite; D444 recorded for triage;
   one new QA build. **DONE 1 Dec (local) - 801 on 800:** D418 'More room', D436 last step, D441 all meters, D434; owner review recorded.
   **DONE 1 Dec (local) - short re-runs:** 801 (pages PASS both: D441 / D421 key; Twin FAIL on the KONKR), 802 (D418 fixed; Green core header FAIL on
   a longer category), 803 (header fixed) - `recheck` all PASS on both. **Next: the owner's OWNER_CHECKS.md; then the release path (section 13, step 3)
   once the owner says go.**
   **DONE 1 Dec (local) - pop10 on 803 (owner: "do 2") and 804:** D434 PASS; the Twin progress chip over the roomy name fixed in 804, verified.
   (was: Next: re-run S1 / S2 on that build) (`sb2run.sh`; every suite in a fresh QA process, the popup gate in batches of 10).
   Owner-only checks still open: A5 / D252, HW-41 controller parts, HW-32, D67, the off_x10 glance.
   Not changed, for the owner's glance: D410, D411, the rest of D421.
1. Hardware sessions S1-S4 with the frozen QA APK: `docs/claude/HW_VALIDATION_RUNBOOK.md` (one `sb2run.sh` command per device,
   graded into `qa-out/<run>/RESULT.txt`; the owner's part is ~7-15 min per device).
2. Grade and record: defects closed only with device evidence; RELEASE_COMPLETION_CHECKLIST A2-A5 and measurable progress.
3. After the owner's GO: merge order PR #26 -> PR #24 -> main; RC freeze (`freeze_rc.py`), signing on the owner's PC,
   `tools/release/PRE_RELEASE_CHECKLIST.md`.
4. Not in v0.7.1: AutoTDP (PR #25, needs HW-40 approval), Smart Art default, D403, GB prototype, new features.
